<template>
  <section class="flex h-full min-h-0 min-w-0 flex-col overflow-hidden rounded-[30px] border border-black/10 bg-[#f8f8f5]/90 shadow-[inset_0_1px_0_rgba(255,255,255,0.6)]">
    <div class="flex items-center justify-between border-b border-black/10 px-5 py-4 md:px-7">
      <div class="flex items-center gap-3">
        <div class="flex h-10 w-10 items-center justify-center rounded-full bg-black text-sm font-medium text-white shadow-[0_14px_30px_rgba(0,0,0,0.12)]">
          智
        </div>
        <div>
          <div class="text-sm font-medium text-black/90">
            聊天式课件生成
          </div>
          <div class="text-xs text-black/40">
            大纲、逐页内容和局部修改都会直接进入当前会话流。
          </div>
        </div>
      </div>

      <div class="flex shrink-0 items-center gap-2">
        <button
          v-if="canExportDraft"
          class="rounded-full border border-black/10 bg-white px-3 py-2 text-xs text-black/75 transition hover:bg-black hover:text-white disabled:cursor-not-allowed disabled:opacity-40"
          :disabled="isExporting || isThinking || isBootstrapping || !!loadingDeckId"
          type="button"
          @click="studio.downloadDeckDraft()"
        >
          {{ isExporting ? '正在导出…' : '导出 PPT' }}
        </button>
        <div role="status" class="hidden items-center gap-2 rounded-full border border-black/10 bg-white/80 px-3 py-2 shadow-sm md:flex">
          <span class="h-2 w-2 animate-pulse rounded-full bg-black/70" />
          <span class="text-xs text-black/50">
            {{ statusLabel }}
          </span>
        </div>
      </div>
    </div>

    <p v-if="loadingDeckId || isBootstrapping" role="status" class="border-b border-black/10 px-5 py-2 text-xs text-black/55 md:hidden">
      正在加载课件…
    </p>
    <div class="relative flex-1 overflow-hidden">
      <div class="pointer-events-none absolute inset-0 bg-[linear-gradient(to_bottom,rgba(255,255,255,0.5),rgba(255,255,255,0))]" />
      <div ref="viewport" class="h-full overflow-y-auto px-3 py-6 md:px-5 md:py-8 lg:px-6">
        <div class="flex min-h-full w-full flex-col gap-6">
          <div
            v-if="!showWelcome"
            class="mx-auto rounded-full border border-black/10 bg-white/80 px-4 py-2 text-xs text-black/40 shadow-sm"
          >
            今日 · 聊天式课件生成器
          </div>

          <div
            v-if="showWelcome"
            class="flex min-h-full flex-1 items-center justify-center py-10 md:py-16"
          >
            <div class="max-w-[760px] text-center">
              <div class="text-[11px] uppercase tracking-[0.28em] text-black/34">
                新工作台
              </div>
              <h2 class="mt-5 text-[clamp(2rem,4vw,3.5rem)] font-semibold tracking-[-0.05em] text-black/88">
                {{ isGuestMode ? '先描述你的课件目标' : '准备好了，直接开始' }}
              </h2>
              <p class="mx-auto mt-4 max-w-[640px] text-[15px] leading-8 text-black/48">
                {{ isGuestMode
                  ? '未登录状态下可以先浏览空白工作台，登录后再继续生成课件、上传资料和做局部修改。'
                  : '这里默认是一轮全新的对话。先提出你的课程目标，生成结构后右侧导航会自动出现。' }}
              </p>
            </div>
          </div>

          <div
            v-for="(message, index) in displayedMessages"
            :key="message.id"
            class="fade-rise flex items-start gap-4"
            :class="message.role === 'user' ? 'justify-end' : 'justify-start'"
            :style="{ animationDelay: `${Math.min(index, 6) * 0.08}s` }"
          >
            <div
              v-if="message.role === 'assistant'"
              class="mt-1 flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-black text-xs font-medium text-white shadow-[0_10px_24px_rgba(0,0,0,0.12)]"
            >
              智
            </div>

            <div
              class="min-w-0 flex flex-col gap-3"
              :class="message.role === 'user' ? 'max-w-[86%] items-end' : 'w-full flex-1 items-start'"
            >
              <div
                class="min-w-[180px] rounded-[26px] px-5 py-4 md:min-w-[240px] md:px-6 md:py-5"
                :class="message.role === 'user'
                  ? 'w-fit max-w-full rounded-tr-md bg-black text-white shadow-[0_14px_40px_rgba(0,0,0,0.12)]'
                  : 'w-fit max-w-[min(760px,100%)] rounded-tl-md border border-black/10 bg-white/90 text-black/70 shadow-[0_10px_30px_rgba(0,0,0,0.05)]'"
              >
                <div class="whitespace-pre-line text-[15px] leading-7">
                  {{ message.text }}
                </div>
              <div
                class="mt-3 text-[11px]"
                :class="message.role === 'user' ? 'text-white/60' : 'text-black/40'"
              >
                {{ message.meta }}
              </div>
            </div>

              <div
                v-if="message.attachments?.length"
                class="flex max-w-[min(760px,100%)] flex-wrap gap-2"
                :class="message.role === 'user' ? 'justify-end' : 'justify-start'"
              >
                <button
                  v-for="attachment in message.attachments"
                  :key="`${message.id}-${attachment.id}`"
                  class="inline-flex max-w-full items-center gap-2 rounded-full border border-black/10 bg-white/88 px-2.5 py-1.5 text-[11px] text-black/62 shadow-sm transition hover:-translate-y-0.5 hover:border-black/20 hover:bg-white"
                  type="button"
                  @click="previewAttachment(attachment)"
                >
                  <span class="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-black/[0.05] text-black/44">
                    <AppIcon class="h-3.5 w-3.5" :name="getAttachmentIconName(attachment.kind)" />
                  </span>
                  <span class="max-w-[220px] truncate font-medium">{{ attachment.name }}</span>
                  <span class="shrink-0 text-black/38">{{ attachment.sizeLabel }}</span>
                </button>
              </div>

              <ChatArtifactBlock
                v-for="artifact in message.artifacts"
                :key="`${message.id}-${artifact.anchorId}`"
                :artifact="artifact"
              />
            </div>

            <div
              v-if="message.role === 'user'"
              class="mt-1 flex h-9 w-9 shrink-0 items-center justify-center rounded-full border border-black/10 bg-white text-xs font-medium text-black/70 shadow-sm"
            >
              老师
            </div>
          </div>

          <div v-if="isThinking" class="fade-rise flex items-start gap-4">
            <div class="mt-1 flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-black text-xs font-medium text-white shadow-[0_10px_24px_rgba(0,0,0,0.12)]">
              智
            </div>
            <div class="w-fit max-w-[360px] min-w-[180px] rounded-[24px] rounded-tl-md border border-black/10 bg-white/90 px-5 py-4 shadow-[0_10px_30px_rgba(0,0,0,0.05)] md:min-w-[240px]">
              <div class="flex items-center gap-2">
                <span class="h-2 w-2 animate-bounce rounded-full bg-black/35" />
                <span class="h-2 w-2 animate-bounce rounded-full bg-black/45 [animation-delay:0.15s]" />
                <span class="h-2 w-2 animate-bounce rounded-full bg-black/60 [animation-delay:0.3s]" />
              </div>
              <div class="mt-3 text-xs text-black/40">
                正在分析课程目标，并同步整理大纲与关键页面……
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="border-t border-black/10 bg-white/70 px-3 py-4 md:px-5 md:py-6 lg:px-6 backdrop-blur-xl">
      <div class="w-full">
        <div
          v-if="showPreferenceCompactBar"
          class="mb-2 rounded-[14px] border border-black/10 bg-white/94 px-3 py-2 shadow-[0_6px_18px_rgba(0,0,0,0.03)]"
        >
          <div class="flex items-center justify-between gap-3">
            <button
              class="flex min-w-0 flex-1 items-center gap-2 rounded-[10px] px-0.5 py-0.5 text-left transition hover:bg-black/[0.02]"
              type="button"
              @click="isPreferenceOpen = true"
            >
              <span class="flex h-6 w-6 shrink-0 items-center justify-center rounded-[9px] bg-[#f7f6f2] text-black/52">
                <AppIcon class="h-3.5 w-3.5" name="sparkles" />
              </span>
              <span class="min-w-0 flex-1">
                <span class="flex items-center gap-2">
                  <span class="text-[12px] font-medium text-black/82">需求引导</span>
                  <span class="rounded-full border border-black/10 bg-white px-2 py-0.5 text-[10px] text-black/44">
                    已应用
                  </span>
                </span>
                <span class="mt-0.5 block truncate text-[10px] text-black/40">
                  {{ preferenceSummary || '点这里可再次调整风格、学情、页数等需求。' }}
                </span>
              </span>
            </button>

            <div class="flex shrink-0 items-center gap-2">
              <button
                class="rounded-full border border-black/10 bg-white px-2.5 py-1 text-[10px] text-black/56 transition hover:bg-black hover:text-white"
                type="button"
                @click="resetPreferenceFields"
              >
                清空
              </button>
              <button
                class="inline-flex items-center gap-1.5 rounded-full border border-black/10 bg-white px-2.5 py-1 text-[10px] text-black/56 transition hover:bg-black hover:text-white"
                type="button"
                @click="isPreferenceOpen = true"
              >
                <span>修改</span>
                <AppIcon class="h-3.5 w-3.5" name="chevron-right" />
              </button>
            </div>
          </div>
        </div>

        <div
          v-else
          class="mb-1.5 rounded-[16px] border border-black/10 bg-white/94 px-2.5 py-2 shadow-[0_6px_18px_rgba(0,0,0,0.03)]"
        >
          <div class="flex items-center justify-between gap-3">
            <button
              class="flex min-w-0 flex-1 items-center gap-2.5 rounded-[12px] px-0.5 py-0.5 text-left transition hover:bg-black/[0.02]"
              type="button"
              @click="isPreferenceOpen = !isPreferenceOpen"
            >
              <span class="flex h-7 w-7 shrink-0 items-center justify-center rounded-[10px] bg-[#f7f6f2] text-black/52">
                <AppIcon class="h-3.5 w-3.5" name="sparkles" />
              </span>

              <span class="min-w-0 flex-1">
                <span class="flex items-center gap-2">
                  <span class="text-[13px] font-medium text-black/82">需求引导</span>
                  <span class="rounded-full border border-black/10 bg-white px-2 py-0.5 text-[10px] text-black/44">
                    选填
                  </span>
                </span>
                <span class="mt-0.5 block truncate text-[11px] text-black/40">
                  {{ preferenceClosedSummary }}
                </span>
              </span>
            </button>

            <button
              class="inline-flex items-center gap-1.5 rounded-full border border-black/10 bg-white px-2.5 py-1 text-[10px] text-black/56 transition hover:bg-black hover:text-white"
              type="button"
              @click="isPreferenceOpen = !isPreferenceOpen"
            >
              <span>{{ isPreferenceOpen ? '收起' : '展开' }}</span>
              <AppIcon
                class="h-3.5 w-3.5 transition-transform duration-300"
                :class="isPreferenceOpen ? 'rotate-90' : 'rotate-0'"
                name="chevron-right"
              />
            </button>
          </div>

          <div
            class="grid transition-all duration-300 ease-out"
            :class="isPreferenceOpen ? 'mt-2 grid-rows-[1fr] opacity-100' : 'mt-0 grid-rows-[0fr] opacity-0'"
          >
            <div class="overflow-hidden">
              <div class="rounded-[16px] border border-black/10 bg-[#fbfaf7] p-2.5">
                <div class="mb-2 text-[10px] leading-5 text-black/42">
                  只在需要时展开填写。风格、学情、页数、年级学科这些信息会在发送时自动附带。
                </div>

                <div class="grid gap-2 md:grid-cols-2 xl:grid-cols-3">
                  <label class="flex items-center gap-3 rounded-[14px] border border-black/10 bg-white px-3 py-2">
                    <span class="shrink-0 rounded-full border border-black/10 bg-[#f7f6f2] px-2.5 py-1 text-[11px] text-black/46">风格</span>
                    <input
                      v-model="preferenceFields.style"
                      class="w-full border-0 bg-transparent text-sm text-black/72 outline-none placeholder:text-black/32"
                      placeholder="如：简洁温和"
                      type="text"
                    >
                  </label>

                  <label class="flex items-center gap-3 rounded-[14px] border border-black/10 bg-white px-3 py-2">
                    <span class="shrink-0 rounded-full border border-black/10 bg-[#f7f6f2] px-2.5 py-1 text-[11px] text-black/46">学情</span>
                    <input
                      v-model="preferenceFields.level"
                      class="w-full border-0 bg-transparent text-sm text-black/72 outline-none placeholder:text-black/32"
                      placeholder="如：学生基础一般"
                      type="text"
                    >
                  </label>

                  <label class="flex items-center gap-3 rounded-[14px] border border-black/10 bg-white px-3 py-2">
                    <span class="shrink-0 rounded-full border border-black/10 bg-[#f7f6f2] px-2.5 py-1 text-[11px] text-black/46">页数</span>
                    <input
                      v-model="preferenceFields.pages"
                      class="w-full border-0 bg-transparent text-sm text-black/72 outline-none placeholder:text-black/32"
                      placeholder="如：12页"
                      type="text"
                    >
                  </label>

                  <label class="flex items-center gap-3 rounded-[14px] border border-black/10 bg-white px-3 py-2">
                    <span class="shrink-0 rounded-full border border-black/10 bg-[#f7f6f2] px-2.5 py-1 text-[11px] text-black/46">年级学科</span>
                    <input
                      v-model="preferenceFields.gradeSubject"
                      class="w-full border-0 bg-transparent text-sm text-black/72 outline-none placeholder:text-black/32"
                      placeholder="如：五年级数学"
                      type="text"
                    >
                  </label>

                  <label class="flex items-center gap-3 rounded-[14px] border border-black/10 bg-white px-3 py-2">
                    <span class="shrink-0 rounded-full border border-black/10 bg-[#f7f6f2] px-2.5 py-1 text-[11px] text-black/46">场景</span>
                    <input
                      v-model="preferenceFields.scenario"
                      class="w-full border-0 bg-transparent text-sm text-black/72 outline-none placeholder:text-black/32"
                      placeholder="如：公开课 / 复习课"
                      type="text"
                    >
                  </label>

                  <label class="flex items-center gap-3 rounded-[14px] border border-black/10 bg-white px-3 py-2 md:col-span-2 xl:col-span-1">
                    <span class="shrink-0 rounded-full border border-black/10 bg-[#f7f6f2] px-2.5 py-1 text-[11px] text-black/46">其他</span>
                    <input
                      v-model="preferenceFields.note"
                      class="w-full border-0 bg-transparent text-sm text-black/72 outline-none placeholder:text-black/32"
                      placeholder="如：互动环节多一点"
                      type="text"
                    >
                  </label>
                </div>

                <div class="mt-2 flex items-center justify-between gap-3 px-1 text-[10px] text-black/40">
                  <span class="min-w-0 truncate">
                    {{ preferenceSummary ? `发送时会自动附带：${preferenceSummary}` : '不填也可以，直接输入主问题即可。' }}
                  </span>
                  <button
                    v-if="preferencePairs.length"
                    class="shrink-0 rounded-full border border-black/10 bg-white px-2.5 py-1 text-[10px] text-black/54 transition hover:bg-black hover:text-white"
                    type="button"
                    @click="resetPreferenceFields"
                  >
                    清空
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div
          v-if="isActionLocked"
          class="mb-3 flex flex-col gap-3 rounded-[24px] border border-black/10 bg-[linear-gradient(180deg,rgba(255,255,255,0.98),rgba(247,245,240,0.96))] p-4 shadow-[0_10px_28px_rgba(0,0,0,0.04)] sm:flex-row sm:items-center sm:justify-between"
        >
          <div>
            <div class="text-sm font-medium text-black/84">
              未登录，智能助手功能已锁定
            </div>
            <div class="mt-1 text-xs leading-6 text-black/48">
              登录后可继续聊天生成、快捷改稿、预览课件和后续导出。
            </div>
          </div>

          <button
            class="inline-flex items-center justify-center rounded-full bg-black px-5 py-2.5 text-sm text-white shadow-[0_10px_24px_rgba(0,0,0,0.12)] transition hover:scale-[1.01] active:scale-[0.98]"
            type="button"
            @click="session.goToAuth('继续使用智能助手功能', '/')"
          >
            登录后继续
          </button>
        </div>

        <div class="rounded-[26px] border border-black/10 bg-white/95 p-3 shadow-[0_12px_40px_rgba(0,0,0,0.06)]">
          <p v-if="backendError" role="alert" class="mb-2 px-2 text-xs leading-5 text-[#9c3f3f]">
            {{ backendError }}
          </p>
          <p v-if="sendError" role="alert" class="mb-2 px-2 text-xs leading-5 text-[#9c3f3f]">
            发送失败，输入和圈选已保留。{{ sendError }}
          </p>
          <input
            ref="attachmentInput"
            class="hidden"
            accept="image/*,.pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.txt,.md,.csv,.json"
            multiple
            type="file"
            @change="handleAttachmentChange"
          >

          <div
            v-if="showComposerContextTray"
            class="mb-2 rounded-[16px] border border-black/10 bg-[linear-gradient(180deg,rgba(250,250,247,0.98),rgba(244,244,241,0.96))] px-3 py-2.5 shadow-[inset_0_1px_0_rgba(255,255,255,0.7)]"
          >
            <div class="flex items-center justify-between gap-3">
              <div class="text-[11px] text-black/50">
                {{ composerAttachments.length }} 个附件将随本轮发送
              </div>
              <button
                class="shrink-0 rounded-full border border-black/10 bg-white px-3 py-1 text-[11px] text-black/56 transition hover:bg-black hover:text-white"
                type="button"
                @click="studio.clearComposerAttachments()"
              >
                清空附件
              </button>
            </div>

            <div class="no-scrollbar mt-2 overflow-x-auto pb-0.5">
              <div class="flex min-w-max gap-2 pr-1">
                <div
                  v-for="attachment in composerAttachments"
                  :key="attachment.id"
                  class="inline-flex max-w-[300px] items-center gap-2 rounded-full border border-black/10 bg-white px-2.5 py-1.5 text-left transition hover:border-black/20 hover:bg-white/95"
                >
                  <button
                    class="inline-flex min-w-0 items-center gap-2 text-left"
                    type="button"
                    @click="previewAttachment(attachment)"
                  >
                    <span class="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-black/[0.05] text-black/44">
                      <AppIcon class="h-3.5 w-3.5" :name="getAttachmentIconName(attachment.kind)" />
                    </span>
                    <span class="max-w-[180px] truncate text-[11px] font-medium text-black/70">
                      {{ attachment.name }}
                    </span>
                    <span class="shrink-0 text-[11px] text-black/42">{{ attachment.sizeLabel }}</span>
                  </button>
                  <button
                    class="flex h-5 w-5 shrink-0 items-center justify-center rounded-full text-sm leading-none text-black/34 transition hover:bg-black hover:text-white"
                    type="button"
                    @click="studio.removeComposerAttachment(attachment.id)"
                  >
                    ×
                  </button>
                </div>
              </div>
            </div>
          </div>

          <div
            v-if="showSelectionSummaryBar"
            class="mb-2 overflow-x-auto rounded-[16px] border border-black/10 bg-[linear-gradient(180deg,rgba(250,250,247,0.98),rgba(245,244,240,0.98))] px-2.5 py-2 shadow-[inset_0_1px_0_rgba(255,255,255,0.72)]"
          >
            <div class="flex min-w-max items-center gap-2 pr-1">
              <div class="shrink-0 rounded-full bg-white/82 px-2.5 py-1 text-[10px] text-black/46">
                局部修改 {{ confirmedSelectionCount }} 已确认
                <span v-if="pendingSelectionCount"> · {{ pendingSelectionCount }} 编辑中</span>
              </div>

              <button
                v-for="selection in selectionSummaryItems"
                :key="selection.id"
                class="inline-flex items-center gap-1.5 rounded-full border px-2.5 py-1.5 text-left transition hover:border-black/20"
                :class="selection.instructionConfirmed
                  ? 'border-black/12 bg-black text-white hover:bg-black/92'
                  : 'border-black/10 bg-white text-black/66 hover:bg-white'"
                :title="`${selection.label}：${selection.instruction?.trim() ?? ''}`"
                type="button"
                @click="handleSelectionSummaryClick(selection.id)"
              >
                <span
                  class="rounded-full px-2 py-0.5 text-[10px]"
                  :class="selection.instructionConfirmed
                    ? 'bg-white/12 text-white/88'
                    : 'bg-[#f3efe5] text-black/54'"
                >
                  {{ selection.instructionConfirmed ? '已确认' : '编辑中' }}
                </span>
                <span class="max-w-[148px] truncate text-[11px] font-medium">
                  {{ selection.label }}
                </span>
                <AppIcon class="h-3.5 w-3.5 shrink-0 opacity-70" name="chevron-right" />
              </button>
            </div>
          </div>

          <div class="flex items-end gap-3">
            <button
              class="flex h-11 w-11 shrink-0 self-center items-center justify-center rounded-full border border-black/10 bg-[#f6f6f4] text-black/60 transition hover:bg-black hover:text-white"
              aria-label="添加多模态附件"
              type="button"
              :disabled="isActionLocked || isBootstrapping || !!loadingDeckId"
              @click="handleComposerAction"
            >
              +
            </button>

            <button
              class="relative flex h-11 w-11 shrink-0 self-center items-center justify-center rounded-full border transition disabled:cursor-not-allowed disabled:opacity-45"
              :class="isVoiceRecording
                ? 'border-black bg-black text-white shadow-[0_14px_34px_rgba(0,0,0,0.14)]'
                : voiceErrorMessage
                  ? 'border-[#b85c5c]/30 bg-[#fff7f4] text-[#9c3f3f] hover:bg-[#9c3f3f] hover:text-white'
                  : 'border-black/10 bg-[#f6f6f4] text-black/60 hover:bg-black hover:text-white'"
              :disabled="!canUseVoiceInput"
              :title="isVoiceSupported ? (isVoiceRecording ? '停止语音输入' : '开始语音输入') : '当前浏览器不支持语音输入'"
              aria-label="语音输入"
              type="button"
              @click="handleVoiceToggle"
            >
              <span
                v-if="isVoiceRecording"
                class="voice-ripple pointer-events-none absolute inset-0 rounded-full border border-black/30"
              />
              <span
                v-if="isVoiceRecording"
                class="voice-ripple voice-ripple-late pointer-events-none absolute inset-0 rounded-full border border-black/20"
              />
              <AppIcon class="relative z-10 h-4.5 w-4.5" name="mic" />
            </button>

            <textarea
              ref="composerInput"
              v-model="composerDraft"
              class="min-h-[56px] flex-1 resize-none rounded-[22px] border-0 bg-[#f7f7f5] px-4 py-3 text-[15px] leading-7 text-black/70 outline-none placeholder:text-black/40 disabled:cursor-not-allowed disabled:opacity-55"
              :placeholder="composerPlaceholder"
              :disabled="isActionLocked || isBootstrapping || !!loadingDeckId"
              rows="2"
              @keydown.enter.exact.prevent="handleSend"
            />

            <button
              class="flex h-11 items-center gap-2 rounded-full bg-black px-5 text-sm text-white shadow-[0_14px_40px_rgba(0,0,0,0.12)] transition hover:scale-[1.02] active:scale-[0.98] disabled:cursor-not-allowed disabled:bg-black/35 disabled:shadow-none disabled:hover:scale-100"
              :disabled="isActionLocked || isThinking || isBootstrapping || !!loadingDeckId"
              type="button"
              @click="handleSend"
            >
              <span>发送</span>
            </button>
          </div>

          <div class="mt-3 flex items-center justify-between px-2 text-xs text-black/40">
            <div class="flex items-center gap-3">
              <span>多模态附件</span>
              <span>课程目标</span>
              <span>局部修改</span>
              <span>教学素材</span>
              <span>语音输入</span>
            </div>
            <span>{{ composerHint }}</span>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue';
import { storeToRefs } from 'pinia';

import AppIcon from '@/components/shared/AppIcon.vue';
import ChatArtifactBlock from '@/components/studio/ChatArtifactBlock.vue';
import { useSessionStore } from '@/stores/session';
import { useStudioStore } from '@/stores/studio';
import type { ComposerAttachment, ComposerAttachmentKind } from '@/types/studio';

interface BrowserSpeechRecognitionAlternative {
  transcript: string;
}

interface BrowserSpeechRecognitionResult {
  isFinal: boolean;
  length: number;
  [index: number]: BrowserSpeechRecognitionAlternative;
}

interface BrowserSpeechRecognitionEvent {
  resultIndex: number;
  results: ArrayLike<BrowserSpeechRecognitionResult>;
}

interface BrowserSpeechRecognitionErrorEvent {
  error: string;
}

interface BrowserSpeechRecognition extends EventTarget {
  continuous: boolean;
  interimResults: boolean;
  lang: string;
  maxAlternatives: number;
  onstart: (() => void) | null;
  onresult: ((event: BrowserSpeechRecognitionEvent) => void) | null;
  onerror: ((event: BrowserSpeechRecognitionErrorEvent) => void) | null;
  onend: (() => void) | null;
  start: () => void;
  stop: () => void;
  abort: () => void;
}

interface BrowserSpeechRecognitionConstructor {
  new (): BrowserSpeechRecognition;
}

const session = useSessionStore();
const studio = useStudioStore();
const { isAiLocked, isGuestMode } = storeToRefs(session);
const {
  backendError,
  canExportDraft,
  canPreviewDeck,
  composerAttachments,
  composerDraft,
  composerSelections,
  focusAnchorId,
  focusRequestKey,
  isBootstrapping,
  isExporting,
  isThinking,
  loadingDeckId,
  messages,
  pendingMessage,
  sendError,
} = storeToRefs(studio);

const viewport = ref<HTMLElement | null>(null);
const attachmentInput = ref<HTMLInputElement | null>(null);
const composerInput = ref<HTMLTextAreaElement | null>(null);
const hasAppliedPreferences = ref(false);
const isPreferenceOpen = ref(false);
const isVoiceSupported = ref(false);
const isVoiceRecording = ref(false);
const voiceStatusMessage = ref('可直接语音描述课程目标，内容会实时写入输入框。');
const voiceErrorMessage = ref('');
const voiceDraftBase = ref('');
const voiceCommittedText = ref('');
const voiceInterimText = ref('');
const speechRecognition = ref<BrowserSpeechRecognition | null>(null);
const preferenceFields = reactive({
  style: '',
  level: '',
  pages: '',
  gradeSubject: '',
  scenario: '',
  note: '',
});

const preferencePairs = computed(() =>
  [
    { label: '风格', value: preferenceFields.style.trim() },
    { label: '学情', value: preferenceFields.level.trim() },
    { label: '页数', value: preferenceFields.pages.trim() },
    { label: '年级学科', value: preferenceFields.gradeSubject.trim() },
    { label: '场景', value: preferenceFields.scenario.trim() },
    { label: '其他', value: preferenceFields.note.trim() },
  ].filter((item) => item.value),
);

const preferenceSummary = computed(() => {
  const summary = preferencePairs.value
    .map((item) => `${item.label}:${item.value}`)
    .join(' / ');

  if (!summary) {
    return '';
  }

    return summary.length > 54 ? `${summary.slice(0, 54)}…` : summary;
});
const preferenceClosedSummary = computed(() => {
  if (preferenceSummary.value) {
    return preferenceSummary.value;
  }

  return '风格、学情、页数、场景这些信息都可以选填，不必常驻展开。';
});

const isActionLocked = computed(() => isGuestMode.value || isAiLocked.value);
const displayedMessages = computed(() => pendingMessage.value ? [...messages.value, pendingMessage.value] : messages.value);
const showWelcome = computed(() => !displayedMessages.value.length && !isThinking.value);
const showPreferenceCompactBar = computed(() =>
  hasAppliedPreferences.value
  && !!preferencePairs.value.length
  && !!messages.value.length
  && !isPreferenceOpen.value,
);
const showComposerContextTray = computed(() => !!composerAttachments.value.length);
const hasSelectionInstructions = computed(() =>
  composerSelections.value.some((item) => item.instruction?.trim()),
);
const filledSelectionInstructionCount = computed(() =>
  composerSelections.value.filter((item) => item.instruction?.trim()).length,
);
const selectionSummaryItems = computed(() =>
  composerSelections.value.filter((item) => item.instruction?.trim()),
);
const confirmedSelectionCount = computed(() =>
  selectionSummaryItems.value.filter((item) => item.instructionConfirmed).length,
);
const pendingSelectionCount = computed(() =>
  selectionSummaryItems.value.length - confirmedSelectionCount.value,
);
const showSelectionSummaryBar = computed(() => !!selectionSummaryItems.value.length);
const voicePreviewText = computed(() => voiceInterimText.value.trim());
const canUseVoiceInput = computed(() => isVoiceSupported.value && !isActionLocked.value && !isThinking.value && !isBootstrapping.value && !loadingDeckId.value);
const composerPlaceholder = computed(() => {
  if (isVoiceRecording.value) {
    return '正在识别语音，可以继续说，识别结果会实时写入输入框……';
  }

  if (isActionLocked.value) {
    return '登录后继续使用智能生成、改稿和预览功能……';
  }

  if (composerAttachments.value.length && composerSelections.value.length) {
    return `已附 ${composerAttachments.value.length} 个文件，右侧已挂载 ${composerSelections.value.length} 个局部元素，告诉智能助手这轮怎么改……`;
  }

  if (composerAttachments.value.length) {
    return `已附 ${composerAttachments.value.length} 个文件，告诉智能助手要如何结合这些资料处理……`;
  }

  if (composerSelections.value.length) {
    return `右侧已挂载 ${composerSelections.value.length} 个局部元素，告诉智能助手你想怎么改这些内容……`;
  }

  return '告诉智能助手这节课的目标、学情，或你想要的课件呈现重点……';
});
const composerHint = computed(() => {
  if (isActionLocked.value) {
    return '当前为只读浏览状态';
  }

  if (composerSelections.value.length && hasSelectionInstructions.value && composerAttachments.value.length) {
    return pendingSelectionCount.value
      ? `已写 ${filledSelectionInstructionCount.value} 条局部要求，其中 ${pendingSelectionCount.value} 条仍在编辑中，附件和圈选内容会一起发送，回车发送`
      : `已确认 ${confirmedSelectionCount.value} 条局部要求，附件和圈选内容会一起发送，回车发送`;
  }

  if (composerSelections.value.length && hasSelectionInstructions.value) {
    return pendingSelectionCount.value
      ? `已写 ${filledSelectionInstructionCount.value} 条局部要求，其中 ${pendingSelectionCount.value} 条仍在编辑中，主输入框写整体方向，回车发送`
      : `已确认 ${confirmedSelectionCount.value} 条局部要求，主输入框写整体方向，回车发送`;
  }

  if (composerAttachments.value.length && composerSelections.value.length) {
    return '右侧结构栏可逐项写局部要求，附件和圈选内容都会一起发送，回车发送';
  }

  if (composerAttachments.value.length) {
    return isVoiceSupported.value
      ? '可继续添加附件、点击麦克风补充语音输入，回车发送'
      : '可继续添加附件或直接发送，回车发送';
  }

  if (composerSelections.value.length) {
    return isVoiceSupported.value
      ? '右侧结构栏可逐项写局部要求，也可点麦克风补充描述，回车发送'
      : '右侧结构栏可逐项写局部要求，点击内容块可继续多选，回车发送';
  }

  if (isVoiceSupported.value) {
    return '点击 + 添加附件，点击麦克风补充语音输入，回车发送，组合键换行';
  }

  return '点击 + 添加附件，点击内容块可加入局部修改，回车发送，组合键换行';
});

const statusLabel = computed(() => {
  if (isActionLocked.value) {
    return '未登录，智能助手功能待登录后开启';
  }

  if (loadingDeckId.value || isBootstrapping.value) {
    return '正在加载课件…';
  }

  if (isThinking.value) {
    return '正在整理课件方案';
  }

  if (isGuestMode.value) {
    return canPreviewDeck.value ? '未登录，可先浏览当前工作台' : '未登录，可先浏览工作台';
  }

  return canPreviewDeck.value ? '课件草稿已同步' : '等待生成课件';
});

async function syncScroll() {
  await nextTick();

  const element = viewport.value;

  if (!element) {
    return;
  }

  element.scrollTo({
    top: element.scrollHeight,
    behavior: 'smooth',
  });
}

function resetPreferenceFields() {
  preferenceFields.style = '';
  preferenceFields.level = '';
  preferenceFields.pages = '';
  preferenceFields.gradeSubject = '';
  preferenceFields.scenario = '';
  preferenceFields.note = '';
  hasAppliedPreferences.value = false;
  isPreferenceOpen.value = false;
}

function buildConfiguredPrompt(prompt: string) {
  if (!preferencePairs.value.length && !composerSelections.value.length && !composerAttachments.value.length) {
    return prompt;
  }

  const sections: string[] = [];

  if (composerAttachments.value.length) {
    sections.push(
      '[attachments]',
      ...composerAttachments.value.map((item, index) => `${index + 1}. ${getAttachmentKindLabel(item.kind)}：${item.name}（${item.sizeLabel}）`),
      '[/attachments]',
      '',
    );
  }

  if (composerSelections.value.length) {
    sections.push(
      '[selected_blocks]',
      ...composerSelections.value.flatMap((item, index) => {
        const lines = [`${index + 1}. ${item.label}：${item.text}`];
        const instruction = item.instruction?.trim();

        if (instruction) {
          lines.push(`   定向要求：${instruction}`);
        }

        return lines;
      }),
      '[/selected_blocks]',
      '',
    );
  }

  if (preferencePairs.value.length) {
    sections.push(
      '[requirements]',
      ...preferencePairs.value.map((item) => `${item.label}：${item.value}`),
      '[/requirements]',
      '',
    );
  }

  sections.push(prompt);

  return sections.join('\n');
}

function buildDisplayPrompt(prompt: string) {
  if (!preferencePairs.value.length && !composerSelections.value.length && !composerAttachments.value.length) {
    return prompt;
  }

  const sections = [prompt];

  if (composerAttachments.value.length) {
    sections.push(
      `已附文件：${composerAttachments.value.map((item) => `${item.name}（${item.sizeLabel}）`).join('，')}`,
    );
  }

  if (composerSelections.value.length) {
    sections.push(
      `已选内容：\n${composerSelections.value.map((item, index) => {
        const instruction = item.instruction?.trim();

        return `${index + 1}. ${item.label}：${item.text}${instruction ? `\n   要求：${instruction}` : ''}`;
      }).join('\n')}`,
    );
  }

  return sections.join('\n\n');
}

function applyHumenXiaoyanDemandGuide(prompt: string) {
  const compact = prompt.replace(/\s+/g, '');
  const isHumenFlow =
    compact.includes('虎门销烟')
    || preferenceFields.gradeSubject.includes('八年级历史')
    || preferenceFields.note.includes('虎门销烟');

  if (!isHumenFlow) {
    return;
  }

  if (compact.includes('虎门销烟')) {
    preferenceFields.gradeSubject = '八年级历史';
    preferenceFields.scenario = '教案与课件共创';
    preferenceFields.note = '主题：虎门销烟；需要课堂互动环节。';
  }

  if (/1课时|1 课时|45分钟|45 分钟/.test(prompt)) {
    preferenceFields.pages = '9页左右';
    preferenceFields.style = '基础知识清楚，自然带出家国情怀';
  }

  if (compact.includes('背景') && compact.includes('经过') && compact.includes('意义')) {
    preferenceFields.style = '稳妥清晰、略有互动';
    preferenceFields.note = '重点：背景、经过、意义，以及与鸦片战争的联系。';
  }

  if (compact.includes('两个都要') || (compact.includes('史实') && compact.includes('原因'))) {
    preferenceFields.level = '会说出史实，并能分析禁烟原因和影响';
  }

  if (compact.includes('难点') || compact.includes('参与感') || compact.includes('太空')) {
    preferenceFields.note = '难点：历史意义、禁烟与鸦片战争关系；加入课堂小游戏和现实禁毒教育。';
  }

  if (compact.includes('就按这个') || compact.includes('按这个来') || compact === '可以') {
    preferenceFields.gradeSubject = '八年级历史';
    preferenceFields.pages = '9页左右';
    preferenceFields.scenario = '45分钟新授课';
    preferenceFields.style = '稳妥清晰、简洁不堆字、略有互动';
    preferenceFields.level = '掌握史实，理解原因、影响和战争联系';
    preferenceFields.note = '主题：虎门销烟；突出林则徐；导入用文字设问；加入课堂小游戏；结尾轻带现实禁毒教育。';
  }
}

function getSpeechRecognitionConstructor() {
  if (typeof window === 'undefined') {
    return null;
  }

  const recognition = (window as Window & {
    SpeechRecognition?: BrowserSpeechRecognitionConstructor;
    webkitSpeechRecognition?: BrowserSpeechRecognitionConstructor;
  }).SpeechRecognition
    ?? (window as Window & { webkitSpeechRecognition?: BrowserSpeechRecognitionConstructor }).webkitSpeechRecognition;

  return recognition ?? null;
}

function buildVoiceDraft(baseText: string, transcript: string) {
  const normalizedBase = baseText.trimEnd();
  const normalizedTranscript = transcript.trim();

  if (!normalizedTranscript) {
    return normalizedBase;
  }

  if (!normalizedBase) {
    return normalizedTranscript;
  }

  return `${normalizedBase}${normalizedBase.endsWith('\n') ? '' : '\n'}${normalizedTranscript}`;
}

function syncVoiceDraft() {
  composerDraft.value = buildVoiceDraft(
    voiceDraftBase.value,
    `${voiceCommittedText.value}${voiceInterimText.value}`.trim(),
  );
}

function stopVoiceInput() {
  speechRecognition.value?.stop();
}

function startVoiceInput() {
  if (!canUseVoiceInput.value) {
    return;
  }

  const RecognitionConstructor = getSpeechRecognitionConstructor();

  if (!RecognitionConstructor) {
    isVoiceSupported.value = false;
    voiceErrorMessage.value = '当前浏览器不支持语音识别，请改用支持语音识别的浏览器演示。';
    voiceStatusMessage.value = '当前环境不支持语音输入。';
    return;
  }

  voiceErrorMessage.value = '';
  voiceDraftBase.value = composerDraft.value;
  voiceCommittedText.value = '';
  voiceInterimText.value = '';

  const recognition = new RecognitionConstructor();
  recognition.lang = 'zh-CN';
  recognition.continuous = true;
  recognition.interimResults = true;
  recognition.maxAlternatives = 1;

  recognition.onstart = () => {
    isVoiceRecording.value = true;
    voiceStatusMessage.value = '正在聆听，请直接说出课程目标、学情或修改要求。';
  };

  recognition.onresult = (event) => {
    let nextFinal = '';
    let nextInterim = '';

    for (let index = event.resultIndex; index < event.results.length; index += 1) {
      const result = event.results[index];
      const transcript = result[0]?.transcript ?? '';

      if (result.isFinal) {
        nextFinal += transcript;
      } else {
        nextInterim += transcript;
      }
    }

    if (nextFinal) {
      voiceCommittedText.value += nextFinal;
    }

    voiceInterimText.value = nextInterim;
    syncVoiceDraft();
  };

  recognition.onerror = (event) => {
    isVoiceRecording.value = false;

    if (event.error === 'not-allowed') {
      voiceErrorMessage.value = '未获得麦克风权限，无法演示语音输入。';
      voiceStatusMessage.value = '请允许浏览器访问麦克风后再试。';
      return;
    }

    if (event.error === 'no-speech') {
      voiceErrorMessage.value = '未识别到清晰语音，请再试一次。';
      voiceStatusMessage.value = '没有收到可识别语音。';
      return;
    }

    voiceErrorMessage.value = `语音识别已中断：${event.error}`;
    voiceStatusMessage.value = '语音输入已停止。';
  };

  recognition.onend = () => {
    isVoiceRecording.value = false;
    voiceInterimText.value = '';
    syncVoiceDraft();

    if (voiceCommittedText.value.trim()) {
      voiceStatusMessage.value = '语音内容已写入输入框，可继续编辑或直接发送。';
      voiceErrorMessage.value = '';
    } else if (!voiceErrorMessage.value) {
      voiceStatusMessage.value = '本次未保留有效语音内容，可再次点击麦克风。';
    }

    speechRecognition.value = null;
    void nextTick(() => composerInput.value?.focus());
  };

  speechRecognition.value = recognition;
  recognition.start();
}

function handleVoiceToggle() {
  if (isVoiceRecording.value) {
    stopVoiceInput();
    return;
  }

  startVoiceInput();
}

function getAttachmentKindLabel(kind: ComposerAttachmentKind) {
  if (kind === 'image') {
    return '图片';
  }

  if (kind === 'document') {
    return '文档';
  }

  return '文件';
}

function getAttachmentIconName(kind: ComposerAttachmentKind): 'image' | 'file' {
  if (kind === 'image') {
    return 'image';
  }

  return 'file';
}

function previewAttachment(attachment: ComposerAttachment) {
  if (!attachment.previewUrl) {
    return;
  }

  window.open(attachment.previewUrl, '_blank', 'noopener,noreferrer');
}

function handleAttachmentChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const files = input.files;

  if (!files?.length) {
    return;
  }

  studio.addComposerAttachments(files);
  input.value = '';
}

function handleComposerAction() {
  attachmentInput.value?.click();
}

function handleSelectionSummaryClick(selectionId: string) {
  studio.focusComposerSelection(selectionId);
}

function submitPrompt(rawPrompt: string) {
  const prompt = rawPrompt.trim()
    || (composerSelections.value.length && composerAttachments.value.length
      ? hasSelectionInstructions.value
        ? '请结合我上传的资料，并分别按每个圈选元素的要求继续修改。'
        : '请结合我上传的资料，按我圈选的内容继续修改。'
      : composerSelections.value.length
        ? hasSelectionInstructions.value
          ? '请分别按每个圈选元素的要求继续修改。'
          : '请按我圈选的内容继续修改。'
        : composerAttachments.value.length
          ? '请结合我上传的资料继续处理。'
          : '');

  if (!prompt && !composerSelections.value.length) {
    return;
  }

  if (isActionLocked.value) {
    session.showLoginNudge('继续和智能助手共创课件', '/');
    return;
  }

  if (isThinking.value || isBootstrapping.value || loadingDeckId.value) {
    return;
  }

  studio.confirmFilledComposerSelections();

  applyHumenXiaoyanDemandGuide(prompt);
  const requirements = preferencePairs.value.map((item) => ({ label: item.label, value: item.value }));
  const shouldCollapsePreferenceGuide = requirements.length > 0;

  studio.sendPrompt(buildConfiguredPrompt(prompt), {
    displayText: buildDisplayPrompt(prompt),
    requirements,
  });

  if (shouldCollapsePreferenceGuide) {
    hasAppliedPreferences.value = true;
    isPreferenceOpen.value = false;
  }
}

function handleSend() {
  if (isVoiceRecording.value) {
    stopVoiceInput();
  }

  submitPrompt(composerDraft.value);
}

watch([() => messages.value.length, isThinking], () => {
  void syncScroll();
});

watch(
  () => messages.value.length,
  (nextLength) => {
    if (!nextLength) {
      hasAppliedPreferences.value = false;
      isPreferenceOpen.value = false;
    }
  },
);

watch(
  () => preferencePairs.value.length,
  (nextLength) => {
    if (!nextLength) {
      hasAppliedPreferences.value = false;
    }
  },
);

watch(
  () => composerSelections.value.length,
  async (nextLength, previousLength) => {
    if (nextLength <= previousLength) {
      return;
    }

    await nextTick();
    composerInput.value?.focus();
  },
);

watch(
  () => composerAttachments.value.length,
  async (nextLength, previousLength) => {
    if (nextLength <= previousLength) {
      return;
    }

    await nextTick();
    composerInput.value?.focus();
  },
);

watch([focusAnchorId, focusRequestKey], async () => {
  await nextTick();

  const matches = viewport.value?.querySelectorAll<HTMLElement>(
    `[data-anchor-id="${focusAnchorId.value}"]`,
  );
  const element = matches?.[matches.length - 1];

  element?.scrollIntoView({
    behavior: 'smooth',
    block: 'start',
  });
});

onMounted(() => {
  isVoiceSupported.value = !!getSpeechRecognitionConstructor();
  void syncScroll();
});

onBeforeUnmount(() => {
  speechRecognition.value?.abort();
});
</script>

<style scoped>
.no-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

.no-scrollbar::-webkit-scrollbar {
  display: none;
}

.voice-ripple {
  animation: voice-ripple 1.35s ease-out infinite;
}

.voice-ripple-late {
  animation-delay: 0.42s;
}

@keyframes voice-ripple {
  0% {
    opacity: 0.5;
    transform: scale(1);
  }

  70% {
    opacity: 0.12;
    transform: scale(1.75);
  }

  100% {
    opacity: 0;
    transform: scale(1.95);
  }
}
</style>
