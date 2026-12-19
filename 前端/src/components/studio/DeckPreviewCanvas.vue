<template>
  <Teleport to="body">
    <Transition name="preview-canvas">
      <div v-if="isPreviewCanvasOpen" class="fixed inset-0 z-[90] p-3 md:p-4">
        <button
          aria-label="关闭预览蒙版"
          class="absolute inset-0 bg-[rgba(19,24,31,0.42)] backdrop-blur-[10px]"
          type="button"
          @click="studio.closePreviewCanvas()"
        />

        <section class="preview-shell relative flex h-full w-full flex-col overflow-hidden rounded-[34px]">
          <header class="flex flex-col gap-4 border-b border-black/8 px-5 py-4 md:flex-row md:items-start md:justify-between md:px-6">
            <div class="min-w-0">
              <div class="text-[11px] uppercase tracking-[0.24em] text-black/36">
                {{ deliverablePreviewSource ? previewKindLabel : '全局预览画布' }}
              </div>
              <h2 class="mt-3 truncate text-[1.9rem] font-semibold leading-[1.02] tracking-[-0.03em] text-black/90">
                {{ deliverablePreviewSource?.title ?? lessonBrief.title }}
              </h2>
              <p class="mt-2 text-sm leading-7 text-black/54">
                {{ deliverablePreviewSource ? previewDescription : `${lessonBrief.subject} · ${lessonBrief.grade} · ${lessonBrief.duration}` }}
              </p>
            </div>

            <div class="flex flex-wrap items-center gap-2">
              <div v-if="!deliverablePreviewSource" class="rounded-full border border-black/8 bg-white/76 px-3 py-2 text-xs text-black/52">
                {{ activeTemplate.name }}
              </div>
              <div v-if="!deliverablePreviewSource" class="rounded-full border border-black/8 bg-white/76 px-3 py-2 text-xs text-black/52">
                {{ currentSlideLabel }}
              </div>
              <div v-if="!deliverablePreviewSource" class="rounded-full border border-black/8 bg-white/76 px-3 py-2 text-xs text-black/52">
                点击页面内容可加入聊天框
              </div>
              <div v-if="deliverablePreviewSource" class="rounded-full border border-black/8 bg-white/76 px-3 py-2 text-xs text-black/52">
                {{ previewSourceBadge }}
              </div>
              <button v-if="!deliverablePreviewSource" class="canvas-action-btn" type="button" @click="handleLocateInChat">
                定位到聊天
              </button>
              <button v-if="deliverablePreviewSource?.downloadUrl" class="canvas-action-btn" type="button" @click="downloadPreviewFile">
                {{ previewDownloadLabel }}
              </button>
              <button class="canvas-close-btn" type="button" @click="studio.closePreviewCanvas()">
                关闭
              </button>
            </div>
          </header>

          <div class="flex min-h-0 flex-1 flex-col px-4 pb-4 pt-4 md:px-6 md:pb-6">
            <div v-if="deliverablePreviewSource" class="file-preview-frame">
              <iframe
                class="file-preview-iframe"
                :src="deliverablePreviewSource.previewUrl"
                :title="deliverablePreviewSource.title"
              />
            </div>

            <template v-else>
            <div class="mb-4 grid gap-3 md:grid-cols-4">
              <article
                v-for="meta in previewMetaCards"
                :key="meta.label"
                class="rounded-[20px] border border-black/8 bg-white/64 px-4 py-3"
              >
                <div class="text-[10px] uppercase tracking-[0.18em] text-black/34">
                  {{ meta.label }}
                </div>
                <div class="mt-2 text-sm font-semibold text-black/84">
                  {{ meta.value }}
                </div>
                <div class="mt-1 text-[11px] leading-5 text-black/46">
                  {{ meta.detail }}
                </div>
              </article>
            </div>

            <div class="flex min-h-0 flex-1 items-center justify-center overflow-auto">
              <article v-if="previewSlide" class="preview-canvas-frame w-full max-w-[1160px]">
                <div class="preview-canvas-stage" :style="previewCanvasStyle">
                  <div class="preview-canvas-page">
                    <div class="preview-abs preview-badge" :style="boxToPercentStyle(SLIDE_LAYOUT.subjectBadge)">
                      <span class="h-2 w-2 shrink-0 rounded-full bg-[color:var(--preview-accent)]" />
                      <span class="truncate">{{ lessonBrief.subject }}</span>
                    </div>
                    <div class="preview-abs preview-badge justify-end" :style="boxToPercentStyle(SLIDE_LAYOUT.pageBadge)">
                      {{ currentSlideLabel }} / 共 {{ totalSlideLabel }} 页
                    </div>

                    <h3 class="preview-abs preview-title" :style="{ ...boxToPercentStyle(SLIDE_LAYOUT.title), fontSize: fontPtToCqw(SLIDE_FONTS.title) }">
                      {{ previewSlide.title }}
                    </h3>

                    <button
                      class="preview-abs preview-selectable preview-objective"
                      :class="{ 'preview-selectable-active': isSelected(getSlideSelection(previewSlide, 'objective', previewSlide.objective).id) }"
                      :style="{ ...boxToPercentStyle(SLIDE_LAYOUT.objective), fontSize: fontPtToCqw(SLIDE_FONTS.objective) }"
                      type="button"
                      @click="toggleSelection(getSlideSelection(previewSlide, 'objective', previewSlide.objective))"
                    >
                      {{ previewSlide.objective }}
                    </button>

                    <div class="preview-abs preview-panel" :style="boxToPercentStyle(SLIDE_LAYOUT.bulletsPanel)">
                      <div class="preview-panel-label">页面要点</div>
                      <div
                        class="absolute flex flex-col gap-[1.1%] overflow-hidden"
                        :style="boxToRelativeStyle(SLIDE_LAYOUT.bulletsText, SLIDE_LAYOUT.bulletsPanel)"
                      >
                        <button
                          v-for="(bullet, index) in previewSlide.bullets"
                          :key="`${previewSlide.id}-${index}`"
                          class="preview-point preview-selectable text-left"
                          :class="{ 'preview-selectable-active': isSelected(getSlideSelection(previewSlide, 'bullet', bullet, index).id) }"
                          type="button"
                          @click="toggleSelection(getSlideSelection(previewSlide, 'bullet', bullet, index))"
                        >
                          <span class="preview-point-index">
                            {{ (index + 1).toString().padStart(2, '0') }}
                          </span>
                          <p class="preview-point-text" :style="{ fontSize: fontPtToCqw(SLIDE_FONTS.bullets) }">
                            {{ bullet }}
                          </p>
                        </button>
                      </div>
                    </div>

                    <div class="preview-abs preview-panel" :style="boxToPercentStyle(SLIDE_LAYOUT.rhythmPanel)">
                      <div class="preview-panel-label">课堂节奏</div>
                      <div class="preview-rhythm-value" :style="{ fontSize: fontPtToCqw(SLIDE_FONTS.duration) }">
                        {{ selectedOutline?.duration ?? lessonBrief.duration }}
                      </div>
                      <div class="preview-rhythm-tone" :style="{ fontSize: fontPtToCqw(SLIDE_FONTS.tone) }">
                        {{ selectedOutline?.tone ?? lessonBrief.scenario }}
                      </div>
                    </div>

                    <button
                      class="preview-abs preview-panel preview-selectable text-left"
                      :class="{ 'preview-selectable-active': isSelected(getSlideSelection(previewSlide, 'narration', previewSlide.narration).id) }"
                      :style="boxToPercentStyle(SLIDE_LAYOUT.narrationPanel)"
                      type="button"
                      @click="toggleSelection(getSlideSelection(previewSlide, 'narration', previewSlide.narration))"
                    >
                      <div class="preview-panel-label">讲述提示 · 同步写入演讲者备注</div>
                      <p class="preview-panel-body" :style="{ fontSize: fontPtToCqw(SLIDE_FONTS.narration) }">
                        {{ previewSlide.narration }}
                      </p>
                    </button>

                    <button
                      class="preview-abs preview-panel preview-selectable text-left"
                      :class="{ 'preview-selectable-active': isSelected(getSlideSelection(previewSlide, 'visual', previewSlide.visual).id) }"
                      :style="boxToPercentStyle(SLIDE_LAYOUT.visualPanel)"
                      type="button"
                      @click="toggleSelection(getSlideSelection(previewSlide, 'visual', previewSlide.visual))"
                    >
                      <div class="preview-panel-label">视觉提示</div>
                      <p class="preview-panel-body" :style="{ fontSize: fontPtToCqw(SLIDE_FONTS.visual) }">
                        {{ previewSlide.visual }}
                      </p>
                    </button>

                    <div class="preview-abs preview-panel" :style="boxToPercentStyle(SLIDE_LAYOUT.progressPanel)">
                      <div class="flex items-center justify-between">
                        <div class="preview-panel-label">课堂进度</div>
                        <div class="preview-progress-value">{{ currentIndex + 1 }} / {{ slideDrafts.length }}</div>
                      </div>
                      <div class="preview-progress-track" :style="progressTrackStyle">
                        <div class="preview-progress-fill" :style="progressFillStyle" />
                      </div>
                    </div>
                  </div>
                </div>
              </article>
            </div>

            <footer class="mt-4 flex flex-col gap-3 border-t border-black/8 pt-4 md:flex-row md:items-center md:justify-between">
              <div class="text-sm leading-7 text-black/52">
                这是面向生成结果的全局蒙版画布预览，可直接翻页检查当前课件草稿。
              </div>

              <div class="flex flex-wrap items-center gap-2">
                <button class="canvas-nav-btn" type="button" :disabled="!hasPrev" @click="goPrev">
                  上一页
                </button>
                <div class="rounded-full border border-black/8 bg-white/76 px-4 py-2 text-sm text-black/62">
                  {{ currentIndex + 1 }} / {{ slideDrafts.length }}
                </div>
                <button class="canvas-nav-btn" type="button" :disabled="!hasNext" @click="goNext">
                  下一页
                </button>
              </div>
            </footer>
            </template>
          </div>
        </section>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, watch } from 'vue';
import { Teleport } from 'vue';
import { storeToRefs } from 'pinia';

import type { ComposerSelection, SlideDraftCard } from '@/types/studio';
import { useStudioStore } from '@/stores/studio';
import {
  SLIDE_FONTS,
  SLIDE_LAYOUT,
  boxToPercentStyle,
  boxToRelativeStyle,
  fontPtToCqw,
  progressFillWidth,
} from '@/utils/deckLayout';

const studio = useStudioStore();
const { activeTemplate, composerSelections, deliverablePreviewSource, isPreviewCanvasOpen, lessonBrief, metrics, outline, previewSlide, selectedPreviewSlideId, slideDrafts } = storeToRefs(studio);

const selectedIds = computed(() => new Set(composerSelections.value.map((item) => item.id)));

const outlineById = computed(() => new Map(outline.value.map((item) => [item.id, item])));

const currentIndex = computed(() =>
  Math.max(
    0,
    slideDrafts.value.findIndex((slide) => slide.id === selectedPreviewSlideId.value),
  ),
);

const selectedOutline = computed(() =>
  previewSlide.value ? outlineById.value.get(previewSlide.value.id) ?? null : null,
);

const currentSlideLabel = computed(() =>
  previewSlide.value ? `第 ${previewSlide.value.id.toString().padStart(2, '0')} 页` : '暂无页面',
);

const hasPrev = computed(() => currentIndex.value > 0);
const hasNext = computed(() => currentIndex.value < slideDrafts.value.length - 1);

const totalSlideLabel = computed(() => slideDrafts.value.length.toString().padStart(2, '0'));

// 进度条使用与 PptxGenJS 导出相同的宽度计算，只是换算成面板内的百分比
const progressTrackStyle = computed(() =>
  boxToRelativeStyle(SLIDE_LAYOUT.progressTrack, SLIDE_LAYOUT.progressPanel),
);
const progressFillStyle = computed(() => {
  const fillWidth = progressFillWidth(currentIndex.value, slideDrafts.value.length);
  const percent = SLIDE_LAYOUT.progressTrack.w > 0 ? (fillWidth / SLIDE_LAYOUT.progressTrack.w) * 100 : 0;
  return { width: `${percent.toFixed(2)}%` };
});

const previewKindLabel = computed(() => {
  if (deliverablePreviewSource.value?.format === 'docx') {
    return '教案文档预览';
  }

  if (deliverablePreviewSource.value?.format === 'html') {
    return '互动游戏预览';
  }

  return '演示文件预览';
});

const previewDescription = computed(() => {
  if (deliverablePreviewSource.value?.format === 'docx') {
    return '正在预览最终返回的 Word 教案内容';
  }

  if (deliverablePreviewSource.value?.format === 'html') {
    return '正在预览最终返回的课堂互动小游戏';
  }

  return '正在预览最终返回的 PPT 演示文件';
});

const previewSourceBadge = computed(() => {
  if (deliverablePreviewSource.value?.format === 'docx') {
    return 'Word 原文件预览';
  }

  if (deliverablePreviewSource.value?.format === 'html') {
    return 'HTML 原文件预览';
  }

  return 'PPT 原文件预览';
});

const previewDownloadLabel = computed(() => {
  if (deliverablePreviewSource.value?.format === 'docx') {
    return '下载教案';
  }

  if (deliverablePreviewSource.value?.format === 'html') {
    return '下载互动游戏';
  }

  return '下载演示文件';
});

const previewMetaCards = computed(() => [
  {
    label: '模板',
    value: activeTemplate.value.name,
    detail: '当前视觉风格',
  },
  {
    label: '页数',
    value: slideDrafts.value.length.toString().padStart(2, '0'),
    detail: '已生成草稿页数',
  },
  {
    label: '效率',
    value: metrics.value[0]?.value ?? '--',
    detail: metrics.value[0]?.label ?? '生成效率',
  },
  {
    label: '当前页',
    value: selectedOutline.value?.duration ?? lessonBrief.value.duration,
    detail: selectedOutline.value?.tone ?? lessonBrief.value.scenario,
  },
]);

const previewCanvasStyle = computed(
  () =>
    ({
      '--preview-accent': activeTemplate.value.accent,
      background: `${activeTemplate.value.preview}, linear-gradient(180deg, rgba(255,255,255,0.94), rgba(244,242,238,0.9))`,
    }) as Record<string, string>,
);

function setBodyLocked(locked: boolean) {
  document.body.style.overflow = locked ? 'hidden' : '';
}

function goPrev() {
  if (!hasPrev.value) {
    return;
  }

  studio.selectPreviewSlide(slideDrafts.value[currentIndex.value - 1].id);
}

function goNext() {
  if (!hasNext.value) {
    return;
  }

  studio.selectPreviewSlide(slideDrafts.value[currentIndex.value + 1].id);
}

function handleLocateInChat() {
  if (previewSlide.value) {
    studio.focusAnchor(`slide-${previewSlide.value.id}`);
  } else {
    studio.focusAnchor('slides-current');
  }

  studio.closePreviewCanvas();
}

function downloadPreviewFile() {
  if (!deliverablePreviewSource.value?.downloadUrl) {
    return;
  }

  void studio.downloadDeckFile(
    deliverablePreviewSource.value.downloadUrl,
    deliverablePreviewSource.value.fileName,
  );
}

function getSlideSelection(
  slide: SlideDraftCard,
  field: 'objective' | 'bullet' | 'narration' | 'visual',
  text: string,
  itemIndex?: number,
) {
  return studio.createSlideSelection(slide, field, text, itemIndex);
}

function isSelected(selectionId: string) {
  return selectedIds.value.has(selectionId);
}

function toggleSelection(selection: ComposerSelection) {
  studio.toggleComposerSelection(selection);
}

function handleKeydown(event: KeyboardEvent) {
  if (!isPreviewCanvasOpen.value) {
    return;
  }

  if (event.key === 'Escape') {
    studio.closePreviewCanvas();
  }

  if (event.key === 'ArrowLeft') {
    if (deliverablePreviewSource.value) {
      return;
    }
    goPrev();
  }

  if (event.key === 'ArrowRight') {
    if (deliverablePreviewSource.value) {
      return;
    }
    goNext();
  }
}

watch(
  isPreviewCanvasOpen,
  (open) => {
    setBodyLocked(open);

    if (open) {
      window.addEventListener('keydown', handleKeydown);
      return;
    }

    window.removeEventListener('keydown', handleKeydown);
  },
  { immediate: true },
);

onBeforeUnmount(() => {
  setBodyLocked(false);
  window.removeEventListener('keydown', handleKeydown);
});
</script>

<style scoped>
.preview-shell {
  border: 1px solid rgba(255, 255, 255, 0.3);
  background:
    radial-gradient(circle at top, rgba(255, 255, 255, 0.88), transparent 30%),
    linear-gradient(180deg, rgba(245, 243, 238, 0.92), rgba(235, 232, 224, 0.9));
  box-shadow: 0 30px 120px rgba(10, 14, 20, 0.32);
  backdrop-filter: blur(20px);
}

.preview-canvas-frame {
  flex: 1 1 auto;
}

.preview-canvas-stage {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 9;
  overflow: hidden;
  border-radius: 30px;
  border: 1px solid rgba(20, 20, 20, 0.08);
  padding: 14px;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.84), 0 24px 48px rgba(14, 18, 26, 0.08);
}

.preview-canvas-stage::after {
  position: absolute;
  right: -54px;
  top: -56px;
  height: 180px;
  width: 180px;
  border-radius: 999px;
  background: radial-gradient(circle, color-mix(in srgb, var(--preview-accent) 22%, transparent), transparent 72%);
  content: '';
  filter: blur(12px);
  pointer-events: none;
}

.preview-canvas-page {
  position: relative;
  height: 100%;
  width: 100%;
  border-radius: 24px;
  border: 1px solid rgba(20, 20, 20, 0.08);
  background:
    radial-gradient(circle at top left, rgba(255, 255, 255, 0.96), transparent 38%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.92), rgba(248, 247, 243, 0.84));
  padding: 0;
  overflow: hidden;
  container-type: size;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.preview-abs {
  position: absolute;
}

.preview-badge {
  display: flex;
  align-items: center;
  gap: 0.5cqw;
  overflow: hidden;
  white-space: nowrap;
  border-radius: 999px;
  border: 1px solid rgba(0, 0, 0, 0.08);
  background: rgba(255, 255, 255, 0.76);
  padding: 0 0.9cqw;
  font-size: 0.92cqw;
  color: rgba(0, 0, 0, 0.55);
}

.preview-title {
  display: flex;
  align-items: center;
  overflow: hidden;
  margin: 0;
  font-weight: 600;
  line-height: 1.06;
  letter-spacing: -0.03em;
  color: rgba(0, 0, 0, 0.92);
}

.preview-objective {
  display: flex;
  align-items: center;
  overflow: hidden;
  border-radius: 1.6cqw;
  border: 1px solid transparent;
  background: transparent;
  padding: 0 1.1cqw;
  text-align: left;
  line-height: 1.45;
  color: rgba(0, 0, 0, 0.58);
}

.preview-panel {
  overflow: hidden;
  border-radius: 1.6cqw;
  border: 1px solid rgba(20, 20, 20, 0.08);
  background: rgba(255, 255, 255, 0.74);
  padding: 1.05cqw 1.25cqw;
}

.preview-panel-label {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 0.78cqw;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: rgba(0, 0, 0, 0.36);
}

.preview-panel-body {
  margin: 0.7cqw 0 0;
  overflow: hidden;
  line-height: 1.5;
  color: rgba(0, 0, 0, 0.56);
}

.preview-rhythm-value {
  margin-top: 0.7cqw;
  overflow: hidden;
  white-space: nowrap;
  font-weight: 600;
  color: rgba(0, 0, 0, 0.86);
}

.preview-rhythm-tone {
  margin-top: 0.4cqw;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  color: rgba(0, 0, 0, 0.48);
}

.preview-progress-value {
  font-size: 0.78cqw;
  color: rgba(0, 0, 0, 0.42);
}

.preview-progress-track {
  position: absolute;
  overflow: hidden;
  border-radius: 999px;
  background: #e6e0d7;
}

.preview-progress-fill {
  height: 100%;
  border-radius: 999px;
  background: var(--preview-accent);
  transition: width 240ms ease;
}

.file-preview-frame {
  min-height: 0;
  flex: 1 1 auto;
  overflow: hidden;
  border-radius: 28px;
  border: 1px solid rgba(20, 20, 20, 0.1);
  background: #f4f2ed;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.86), 0 24px 54px rgba(14, 18, 26, 0.1);
}

.file-preview-iframe {
  height: 100%;
  min-height: 100%;
  width: 100%;
  border: 0;
  background: #f4f2ed;
}

.preview-point {
  display: grid;
  grid-template-columns: 2.5cqw minmax(0, 1fr);
  gap: 0.85cqw;
  border-radius: 1.4cqw;
  border: 1px solid rgba(20, 20, 20, 0.08);
  background: rgba(255, 255, 255, 0.74);
  padding: 0.75cqw 0.9cqw;
}

.preview-point-index {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 2.5cqw;
  width: 2.5cqw;
  border-radius: 999px;
  background: color-mix(in srgb, var(--preview-accent) 14%, white);
  color: color-mix(in srgb, var(--preview-accent) 72%, black);
  font-size: 0.82cqw;
  font-weight: 600;
}

.preview-point-text {
  margin: 0;
  overflow: hidden;
  line-height: 1.45;
  color: rgba(0, 0, 0, 0.68);
}

.preview-selectable {
  transition:
    transform 180ms ease,
    border-color 180ms ease,
    background-color 180ms ease,
    box-shadow 180ms ease;
}

.preview-selectable:hover {
  transform: translateY(-1px);
  border-color: rgba(20, 20, 20, 0.2);
  background: rgba(255, 255, 255, 0.92);
}

.preview-selectable-active {
  border-color: rgba(20, 20, 20, 0.22);
  background: rgba(255, 255, 255, 0.98);
  box-shadow: 0 0 0 1px rgba(20, 20, 20, 0.06);
}

.preview-selectable-active:hover {
  background: rgba(255, 255, 255, 0.98);
}

.canvas-action-btn,
.canvas-close-btn,
.canvas-nav-btn {
  border-radius: 999px;
  padding: 0.62rem 0.95rem;
  font-size: 0.82rem;
  transition: transform 180ms ease, box-shadow 180ms ease, background-color 180ms ease, color 180ms ease, border-color 180ms ease;
}

.canvas-action-btn:hover,
.canvas-close-btn:hover,
.canvas-nav-btn:hover:not(:disabled) {
  transform: translateY(-1px);
}

.canvas-action-btn {
  border: 1px solid rgba(20, 20, 20, 0.08);
  background: rgba(255, 255, 255, 0.86);
  color: rgba(20, 20, 20, 0.68);
}

.canvas-close-btn {
  border: 1px solid rgba(255, 255, 255, 0.08);
  background: linear-gradient(180deg, #3f4758 0%, #2f3645 100%);
  color: rgba(255, 255, 255, 0.94);
  box-shadow: 0 10px 18px rgba(29, 37, 52, 0.18);
}

.canvas-nav-btn {
  border: 1px solid rgba(20, 20, 20, 0.08);
  background: rgba(255, 255, 255, 0.8);
  color: rgba(20, 20, 20, 0.66);
}

.canvas-nav-btn:disabled {
  cursor: default;
  opacity: 0.42;
}

.preview-canvas-enter-active,
.preview-canvas-leave-active {
  transition: opacity 240ms ease, transform 260ms ease;
}

.preview-canvas-enter-from,
.preview-canvas-leave-to {
  opacity: 0;
  transform: scale(0.985);
}

@media (max-width: 1023px) {
  .preview-canvas-stage {
    aspect-ratio: auto;
    min-height: 540px;
  }

  .preview-canvas-page {
    padding: 18px;
  }
}
</style>
