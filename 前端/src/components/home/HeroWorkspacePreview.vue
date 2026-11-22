<template>
  <div class="glass-panel rounded-[34px] p-3">
    <div class="flex min-h-[640px] gap-4 rounded-[30px] border border-black/10 bg-white/50 p-3">
      <aside class="hidden w-[220px] shrink-0 flex-col rounded-[26px] border border-black/10 bg-white/75 p-4 lg:flex">
        <div class="flex items-center justify-between">
          <div>
            <div class="text-[11px] uppercase tracking-[0.24em] text-black/40">
              导航
            </div>
            <div class="mt-2 text-lg font-medium text-black/80">
              课件结构导航
            </div>
          </div>
          <button class="rounded-full border border-black/10 bg-white px-3 py-1.5 text-xs text-black/60 transition hover:bg-black hover:text-white">
            新建
          </button>
        </div>

        <div class="mt-4 rounded-[22px] border border-black/10 bg-black/[0.028] p-4">
          <div class="text-xs text-black/40">
            当前会话
          </div>
          <div class="mt-2 text-sm leading-6 text-black/60">
            五年级数学公开课。聊天里已生成大纲、重点页面和一轮局部修改。
          </div>
        </div>

        <div class="mt-4 space-y-2">
          <button
            v-for="item in leftNav"
            :key="item.label"
            class="w-full rounded-[18px] px-3 py-3 text-left text-sm transition"
            :class="item.active ? 'bg-black text-white shadow-[0_14px_30px_rgba(0,0,0,0.14)]' : 'text-black/60 hover:bg-black/[0.04]'"
          >
            <div>{{ item.label }}</div>
            <div
              class="mt-1 text-xs"
              :class="item.active ? 'text-white/60' : 'text-black/40'"
            >
              {{ item.meta }}
            </div>
          </button>
        </div>

        <div class="mt-auto rounded-[22px] border border-black/10 bg-white/80 p-4">
          <div class="text-[11px] uppercase tracking-[0.22em] text-black/40">
            状态
          </div>
          <div class="mt-3 flex items-center gap-2 text-sm text-black/60">
            <span class="relative flex h-2.5 w-2.5">
              <span class="absolute inline-flex h-full w-full animate-ping rounded-full bg-black/20" />
              <span class="relative inline-flex h-2.5 w-2.5 rounded-full bg-black/70" />
            </span>
            聊天式课件已就绪
          </div>
        </div>
      </aside>

      <main class="flex min-w-0 flex-1 flex-col overflow-hidden rounded-[28px] border border-black/10 bg-[#f7f7f3]/90">
        <div class="flex items-center justify-between border-b border-black/10 px-5 py-4 md:px-6">
          <div class="flex items-center gap-3">
            <div class="flex h-10 w-10 items-center justify-center rounded-full bg-black text-sm font-semibold text-white">
              智
            </div>
            <div>
              <div class="text-sm font-medium text-black/90">
                聊天式课件生成器
              </div>
              <div class="text-xs text-black/40">
                大纲、逐页内容、局部修改都直接出现在对话里
              </div>
            </div>
          </div>

          <div class="hidden items-center gap-2 rounded-full border border-black/10 bg-white/80 px-3 py-2 text-xs text-black/50 md:flex">
            <span class="h-2 w-2 animate-pulse rounded-full bg-black/70" />
            聊天式工作流
          </div>
        </div>

        <div class="relative flex-1 overflow-hidden">
          <div class="absolute inset-0 bg-[linear-gradient(to_bottom,rgba(255,255,255,0.55),rgba(255,255,255,0))]" />
          <div class="h-full overflow-y-auto px-4 py-6 md:px-8">
            <div class="mx-auto flex max-w-[920px] flex-col gap-5">
              <div class="mx-auto rounded-full border border-black/10 bg-white/80 px-4 py-2 text-xs text-black/40">
                今日 · 聊天式课件生成
              </div>

              <div class="fade-rise flex items-start justify-end gap-4">
                <div class="w-fit max-w-[78%] min-w-[220px] rounded-[26px] rounded-tr-md bg-black px-5 py-4 text-white shadow-[0_14px_40px_rgba(0,0,0,0.12)] md:min-w-[260px] md:px-6">
                  <div class="text-[15px] leading-7">
                    先给我一个适合公开课的结构，后面我会按页继续改。
                  </div>
                  <div class="mt-3 text-[11px] text-white/60">
                    刚刚
                  </div>
                </div>
                <div class="mt-1 flex h-9 w-9 shrink-0 items-center justify-center rounded-full border border-black/10 bg-white text-xs font-medium text-black/70 shadow-sm">
                  你
                </div>
              </div>

              <div class="fade-rise flex items-start gap-4" style="animation-delay: 0.12s">
                <div class="mt-1 flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-black text-xs font-medium text-white shadow-[0_10px_24px_rgba(0,0,0,0.12)]">
                  智
                </div>
                <div class="flex max-w-[82%] min-w-0 flex-col gap-3">
                  <div class="w-fit min-w-[240px] max-w-full rounded-[26px] rounded-tl-md border border-black/10 bg-white/90 px-5 py-4 text-black/70 shadow-[0_10px_30px_rgba(0,0,0,0.05)] md:px-6">
                    <div class="text-[15px] leading-7">
                      可以。我先把大纲和关键页面直接插进这条对话里，后续你点名哪一页，我就继续沿着聊天追加修改结果。
                    </div>
                    <div class="mt-3 text-[11px] text-black/40">
                      已插入聊天结果
                    </div>
                  </div>

                  <section class="rounded-[28px] border border-black/10 bg-white/92 p-4 shadow-[0_10px_30px_rgba(0,0,0,0.05)] md:p-5">
                    <div class="flex items-start justify-between gap-3">
                      <div>
                        <div class="text-[11px] uppercase tracking-[0.22em] text-black/38">
                          已插入大纲
                        </div>
                        <h3 class="mt-3 text-lg font-semibold text-black/88">
                          课件大纲
                        </h3>
                      </div>
                      <div class="rounded-full border border-black/10 bg-black/[0.03] px-3 py-1 text-[10px] uppercase tracking-[0.18em] text-black/42">
                        3 页预览
                      </div>
                    </div>

                    <div class="mt-4 grid gap-3 md:grid-cols-3">
                      <article
                        v-for="item in outlinePreview"
                        :key="item.id"
                        class="rounded-[20px] border border-black/10 bg-[#f8f8f4] p-4"
                      >
                        <div class="flex items-center justify-between gap-3">
                          <div class="flex h-8 w-8 items-center justify-center rounded-full bg-black text-xs font-semibold text-white">
                            {{ item.id }}
                          </div>
                          <div class="text-xs text-black/42">
                            {{ item.duration }}
                          </div>
                        </div>
                        <div class="mt-3 text-sm font-medium text-black/84">
                          {{ item.title }}
                        </div>
                        <div class="mt-2 text-xs leading-6 text-black/52">
                          {{ item.summary }}
                        </div>
                      </article>
                    </div>
                  </section>

                  <section class="rounded-[28px] border border-black/10 bg-white/92 p-4 shadow-[0_10px_30px_rgba(0,0,0,0.05)] md:p-5">
                    <div class="flex items-start justify-between gap-3">
                      <div>
                        <div class="text-[11px] uppercase tracking-[0.22em] text-black/38">
                          已插入逐页内容
                        </div>
                        <h3 class="mt-3 text-lg font-semibold text-black/88">
                          逐页内容草稿
                        </h3>
                      </div>
                      <div class="rounded-full border border-black/10 bg-black/[0.03] px-3 py-1 text-[10px] uppercase tracking-[0.18em] text-black/42">
                        2 页重点页
                      </div>
                    </div>

                    <div class="mt-4 space-y-3">
                      <article
                        v-for="slide in slidePreview"
                        :key="slide.id"
                        class="rounded-[22px] border border-black/10 bg-[#f8f8f4] p-4"
                      >
                        <div class="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
                          <div>
                            <div class="text-[11px] uppercase tracking-[0.2em] text-black/38">
                              第 {{ slide.id }} 页
                            </div>
                            <div class="mt-2 text-base font-semibold text-black/86">
                              {{ slide.title }}
                            </div>
                          </div>
                          <div class="rounded-full border border-black/10 bg-white px-3 py-1 text-xs text-black/45">
                            {{ slide.objective }}
                          </div>
                        </div>
                        <div class="mt-4 grid gap-3 lg:grid-cols-[minmax(0,1fr)_220px]">
                          <div class="rounded-[18px] border border-black/10 bg-white p-4">
                            <div class="text-xs uppercase tracking-[0.2em] text-black/35">
                              页面内容
                            </div>
                            <div class="mt-3 space-y-2">
                              <div
                                v-for="point in slide.points"
                                :key="point"
                                class="flex gap-3 text-sm leading-6 text-black/56"
                              >
                                <span class="mt-2 h-1.5 w-1.5 rounded-full bg-black/70" />
                                <span>{{ point }}</span>
                              </div>
                            </div>
                          </div>
                          <div class="rounded-[18px] border border-black/10 bg-white p-4">
                            <div class="text-xs uppercase tracking-[0.2em] text-black/35">
                              讲述提示
                            </div>
                            <div class="mt-3 text-sm leading-6 text-black/56">
                              {{ slide.hint }}
                            </div>
                          </div>
                        </div>
                      </article>
                    </div>
                  </section>

                  <section class="rounded-[28px] border border-black/10 bg-white/92 p-4 shadow-[0_10px_30px_rgba(0,0,0,0.05)] md:p-5">
                    <div class="flex items-start justify-between gap-3">
                      <div>
                        <div class="text-[11px] uppercase tracking-[0.22em] text-black/38">
                          已插入修改结果
                        </div>
                        <h3 class="mt-3 text-lg font-semibold text-black/88">
                          局部修改结果
                        </h3>
                      </div>
                      <div class="rounded-full bg-black px-3 py-1 text-[10px] uppercase tracking-[0.18em] text-white/80">
                        已更新
                      </div>
                    </div>

                    <div class="mt-4 rounded-[22px] border border-black/10 bg-[#f8f8f4] p-4">
                      <div class="text-sm font-medium text-black/84">
                        课堂练习与互动设计
                      </div>
                      <div class="mt-3 space-y-2">
                        <div
                          v-for="change in revisions"
                          :key="change"
                          class="flex gap-3 text-sm leading-6 text-black/56"
                        >
                          <span class="mt-2 h-1.5 w-1.5 rounded-full bg-black/70" />
                          <span>{{ change }}</span>
                        </div>
                      </div>
                    </div>
                  </section>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="border-t border-black/10 bg-white/70 px-4 py-4 md:px-7 md:py-5">
          <div class="mx-auto max-w-[900px]">
            <div class="rounded-[30px] border border-black/10 bg-white/95 p-3 shadow-[0_12px_40px_rgba(0,0,0,0.06)]">
              <div class="flex items-end gap-3">
                <button class="flex h-11 w-11 shrink-0 items-center justify-center rounded-full border border-black/10 bg-[#f5f5f1] text-black/60 transition hover:bg-black hover:text-white">
                  +
                </button>
                <div class="min-h-[52px] flex-1 rounded-[22px] bg-[#f7f7f4] px-4 py-3 text-[15px] leading-7 text-black/40">
                  例如：把第 4 页探究过程改得更适合公开课评委听……
                </div>
                <button class="flex h-11 items-center gap-2 rounded-full bg-black px-5 text-sm text-white shadow-[0_14px_40px_rgba(0,0,0,0.12)] transition hover:scale-[1.02] active:scale-[0.98]">
                  发送
                </button>
              </div>

              <div class="mt-3 flex items-center justify-between px-2 text-xs text-black/40">
                <div class="flex items-center gap-3">
                  <span>直接生成大纲</span>
                  <span>按页改稿</span>
                  <span>继续追问</span>
                </div>
                <span>回车发送</span>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
const leftNav = [
  {
    label: '大纲总览',
    meta: '8 页结构',
    active: true,
  },
  {
    label: '逐页内容',
    meta: '4 个重点页',
    active: false,
  },
  {
    label: '局部修改',
    meta: '最近改了练习页',
    active: false,
  },
  {
    label: '页面定位',
    meta: '点击跳到对应聊天卡片',
    active: false,
  },
];

const outlinePreview = [
  {
    id: 1,
    title: '封面与课堂问题',
    summary: '先抛出“花坛面积怎么求”，把学生拉进问题。',
    duration: '2 分钟',
  },
  {
    id: 4,
    title: '动手剪拼',
    summary: '把平行四边形转成长方形，讲清公式来源。',
    duration: '5 分钟',
  },
  {
    id: 6,
    title: '课堂练习',
    summary: '用观察、判断、追问做一轮高参与互动。',
    duration: '6 分钟',
  },
];

const slidePreview = [
  {
    id: 4,
    title: '动手剪拼',
    objective: '把转化过程讲清楚',
    points: [
      '用 3 步动画展示剪下、平移、拼成长方形。',
      '用同色高亮标出“底不变、高不变”的对应关系。',
    ],
    hint: '先让学生说，再由老师收束“为什么面积不变”。',
  },
  {
    id: 6,
    title: '课堂练习',
    objective: '让学生真正说出公式',
    points: [
      '第一题基础代入，第二题辨析“高”，第三题做判断纠错。',
      '答案延后出现，先留给老师追问与学生回答。',
    ],
    hint: '先让学生表态，再追问“你为什么这样判断”。',
  },
];

const revisions = [
  '导入页加入猜想提问与学生回答摘录位',
  '练习页改成“观察 - 判断 - 追问”三段式互动',
  '局部改稿结果不跳页，继续沿聊天往下追加',
];
</script>
