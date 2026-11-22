<template>
  <section
    class="w-full rounded-[28px] border border-black/10 bg-white/92 p-4 shadow-[0_10px_30px_rgba(0,0,0,0.05)] md:p-5"
    :data-anchor-id="artifact.anchorId"
  >
    <div class="flex items-start justify-between gap-3">
      <div>
        <div class="text-[11px] uppercase tracking-[0.22em] text-black/38">
          {{ kindLabel }}
        </div>
        <h3 class="mt-3 text-lg font-semibold text-black/88">
          {{ artifact.title }}
        </h3>
      </div>

      <div class="flex items-center gap-2">
        <div class="rounded-full border border-black/10 bg-black/[0.03] px-3 py-1 text-[10px] uppercase tracking-[0.18em] text-black/42">
          {{ badgeLabel }}
        </div>
        <div
          v-if="artifact.kind === 'outline' || artifact.kind === 'slides'"
          class="rounded-full border border-black/10 bg-white px-3 py-1 text-[10px] text-black/42"
        >
          点击内容块加入聊天框
        </div>
      </div>
    </div>

    <p class="mt-3 text-sm leading-7 text-black/56">
      {{ artifact.description }}
    </p>

    <div v-if="artifact.kind === 'deliverable'" class="mt-5">
      <div class="rounded-[24px] border border-black/10 bg-[#f8f8f4] p-4 md:p-5">
        <div class="flex items-start justify-between gap-4">
          <div class="flex min-w-0 items-start gap-3">
            <div class="flex h-12 w-12 shrink-0 items-center justify-center rounded-[16px] bg-black text-white shadow-[0_12px_24px_rgba(0,0,0,0.12)]">
              <AppIcon class="h-5 w-5" name="file" />
            </div>
            <div class="min-w-0">
              <div class="truncate text-base font-semibold text-black/88">
                {{ displayFileName }}
              </div>
              <div class="mt-1 text-xs text-black/48">
                {{ deliverableMeta }}
              </div>
              <div class="mt-2 text-sm text-black/56">
                来源：{{ artifact.sourceLabel }}
              </div>
            </div>
          </div>

          <div class="rounded-full border border-black/10 bg-white px-3 py-1 text-[10px] uppercase tracking-[0.18em] text-black/42">
            可用
          </div>
        </div>

        <div class="mt-4 flex flex-wrap items-center gap-2">
          <button
            v-if="canPreviewDeliverable"
            class="inline-flex items-center gap-2 rounded-full border border-black/10 bg-white px-3.5 py-2 text-sm font-medium text-black/66 shadow-sm transition hover:-translate-y-0.5 hover:border-black/18 hover:bg-white"
            type="button"
            @click="previewDeliverable"
          >
            <AppIcon class="h-4 w-4" name="eye" />
            <span>{{ previewButtonLabel }}</span>
          </button>
          <button
            class="inline-flex items-center gap-2 rounded-full bg-black px-3.5 py-2 text-sm font-medium text-white shadow-[0_10px_22px_rgba(0,0,0,0.12)] transition hover:-translate-y-0.5"
            type="button"
            @click="downloadDeliverable"
          >
            <AppIcon class="h-4 w-4" name="download" />
            <span>{{ downloadButtonLabel }}</span>
          </button>
        </div>
      </div>
    </div>

    <div v-else-if="artifact.kind === 'outline'" class="mt-5 grid gap-3 md:grid-cols-2">
      <button
        v-for="item in artifact.items"
        :key="item.id"
        class="context-selectable rounded-[22px] border border-black/10 bg-[#f8f8f4] p-4 text-left"
        :class="{ 'context-selectable-active': isSelected(getOutlineSelection(item).id) }"
        :data-anchor-id="getOutlineSelection(item).anchorId"
        type="button"
        @click="toggleSelection(getOutlineSelection(item))"
      >
        <div class="flex items-center justify-between gap-3">
          <div class="flex items-center gap-3">
            <div class="flex h-8 w-8 items-center justify-center rounded-full bg-black text-xs font-semibold text-white">
              {{ item.id }}
            </div>
            <div class="text-sm font-medium text-black/84">
              {{ item.title }}
            </div>
          </div>
          <div class="text-xs text-black/42">
            {{ item.duration }}
          </div>
        </div>
        <div class="mt-3 text-sm leading-6 text-black/56">
          {{ item.summary }}
        </div>
        <div class="mt-3 inline-flex rounded-full bg-black/[0.04] px-3 py-1 text-xs text-black/42">
          {{ item.tone }}
        </div>
      </button>
    </div>

    <div v-else-if="artifact.kind === 'slides'" class="mt-5 space-y-3">
      <article
        v-for="slide in artifact.slides"
        :key="slide.id"
        class="rounded-[24px] border border-black/10 bg-[#f8f8f4] p-4 md:p-5"
        :data-anchor-id="`slide-${slide.id}`"
      >
        <div class="flex flex-col gap-3 md:flex-row md:items-start md:justify-between">
          <div>
            <div class="text-[11px] uppercase tracking-[0.2em] text-black/38">
              第 {{ slide.id }} 页
            </div>
            <div class="mt-2 text-lg font-semibold text-black/88">
              {{ slide.title }}
            </div>
          </div>
          <button
            class="context-selectable rounded-full border border-black/10 bg-white px-3 py-1 text-left text-xs text-black/46"
            :class="{ 'context-selectable-active': isSelected(getSlideSelection(slide, 'objective', slide.objective).id) }"
            type="button"
            @click="toggleSelection(getSlideSelection(slide, 'objective', slide.objective))"
          >
            {{ slide.objective }}
          </button>
        </div>

        <div class="mt-4 grid gap-4 lg:grid-cols-[minmax(0,1fr)_260px]">
          <div class="rounded-[20px] border border-black/10 bg-white p-4">
            <div class="text-xs uppercase tracking-[0.2em] text-black/35">
              页面内容
            </div>
            <div class="mt-3 space-y-3">
              <div
                v-for="(point, index) in slide.bullets"
                :key="`${slide.id}-${index}`"
              >
                <button
                  class="context-selectable flex w-full gap-3 rounded-[18px] border border-transparent px-3 py-2 text-left text-sm leading-6 text-black/58"
                  :class="{ 'context-selectable-active border-black/10 bg-[#f8f8f4]': isSelected(getSlideSelection(slide, 'bullet', point, index).id) }"
                  type="button"
                  @click="toggleSelection(getSlideSelection(slide, 'bullet', point, index))"
                >
                  <span class="mt-2 h-1.5 w-1.5 rounded-full bg-black/70" />
                  <span>{{ point }}</span>
                </button>
              </div>
            </div>
          </div>

          <div class="space-y-3">
            <button
              class="context-selectable w-full rounded-[20px] border border-black/10 bg-white p-4 text-left"
              :class="{ 'context-selectable-active': isSelected(getSlideSelection(slide, 'narration', slide.narration).id) }"
              type="button"
              @click="toggleSelection(getSlideSelection(slide, 'narration', slide.narration))"
            >
              <div class="text-xs uppercase tracking-[0.2em] text-black/35">
                讲述提示
              </div>
              <div class="mt-3 text-sm leading-6 text-black/56">
                {{ slide.narration }}
              </div>
            </button>
            <button
              class="context-selectable w-full rounded-[20px] border border-black/10 bg-white p-4 text-left"
              :class="{ 'context-selectable-active': isSelected(getSlideSelection(slide, 'visual', slide.visual).id) }"
              type="button"
              @click="toggleSelection(getSlideSelection(slide, 'visual', slide.visual))"
            >
              <div class="text-xs uppercase tracking-[0.2em] text-black/35">
                视觉提示
              </div>
              <div class="mt-3 text-sm leading-6 text-black/56">
                {{ slide.visual }}
              </div>
            </button>
          </div>
        </div>
      </article>
    </div>

    <div v-else class="mt-5 rounded-[22px] border border-black/10 bg-[#f8f8f4] p-4 md:p-5">
      <div class="flex items-center justify-between gap-3">
        <div class="text-sm font-medium text-black/84">
          {{ artifact.target }}
        </div>
        <div class="rounded-full bg-black px-3 py-1 text-[10px] uppercase tracking-[0.18em] text-white/80">
          已更新
        </div>
      </div>
      <div class="mt-4 space-y-3">
        <div
          v-for="change in artifact.changes"
          :key="change"
          class="flex gap-3 text-sm leading-6 text-black/58"
        >
          <span class="mt-2 h-1.5 w-1.5 rounded-full bg-black/70" />
          <span>{{ change }}</span>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { storeToRefs } from 'pinia';

import AppIcon from '@/components/shared/AppIcon.vue';
import type { ChatArtifact, ComposerSelection, SlideDraftCard, SlideOutlineItem } from '@/types/studio';
import { useStudioStore } from '@/stores/studio';

const props = defineProps<{
  artifact: ChatArtifact;
}>();

const studio = useStudioStore();
const { composerSelections } = storeToRefs(studio);

const selectedIds = computed(() => new Set(composerSelections.value.map((item) => item.id)));

const formatLabel = computed(() => {
  if (props.artifact.kind !== 'deliverable') {
    return '';
  }

  if (props.artifact.format === 'pptx') {
    return '演示文件';
  }

  if (props.artifact.format === 'docx') {
    return '教案文档';
  }

  return '互动游戏';
});

const displayFileName = computed(() => {
  if (props.artifact.kind !== 'deliverable') {
    return '';
  }

  return props.artifact.fileName.replace(/\.(pptx|docx|html)$/i, '');
});

const deliverableMeta = computed(() => {
  if (props.artifact.kind !== 'deliverable') {
    return '';
  }

  if (props.artifact.format === 'pptx') {
    return `${props.artifact.slideCount} 页 · ${props.artifact.updatedAt} · ${formatLabel.value}`;
  }

  return `${props.artifact.updatedAt} · ${formatLabel.value}`;
});

const isHumenXiaoyanDeliverable = computed(() => {
  if (props.artifact.kind !== 'deliverable') {
    return false;
  }

  return [props.artifact.fileName, props.artifact.title, props.artifact.sourceLabel]
    .filter(Boolean)
    .some((value) => value.includes('虎门销烟'));
});

const deliverablePreviewUrl = computed(() => {
  if (props.artifact.kind !== 'deliverable') {
    return '';
  }

  if (props.artifact.previewUrl) {
    return props.artifact.previewUrl;
  }

  if (!isHumenXiaoyanDeliverable.value) {
    return '';
  }

  if (props.artifact.format === 'docx') {
    return '/humen-xiaoyan-lesson-plan-preview.html?v=word-source';
  }

  if (props.artifact.format === 'html') {
    return '/humen-opium-destruction-game.html?v=interactive-game';
  }

  return '/humen-xiaoyan-preview.html?v=powerpoint-export';
});

const deliverableDownloadUrl = computed(() => {
  if (props.artifact.kind !== 'deliverable') {
    return '';
  }

  if (props.artifact.downloadUrl) {
    return props.artifact.downloadUrl;
  }

  if (!isHumenXiaoyanDeliverable.value) {
    return '';
  }

  if (props.artifact.format === 'docx') {
    return '/humen-xiaoyan-lesson-plan.docx';
  }

  if (props.artifact.format === 'html') {
    return '/humen-opium-destruction-game.html';
  }

  return '/humen-xiaoyan.pptx';
});

const canPreviewDeliverable = computed(() => {
  if (props.artifact.kind !== 'deliverable') {
    return false;
  }

  return Boolean(deliverablePreviewUrl.value);
});

const previewButtonLabel = computed(() => {
  if (props.artifact.kind !== 'deliverable') {
    return '预览';
  }

  if (props.artifact.format === 'pptx') {
    return '预览演示文件';
  }

  if (props.artifact.format === 'docx') {
    return '预览教案';
  }

  return '预览互动游戏';
});

const downloadButtonLabel = computed(() => {
  if (props.artifact.kind !== 'deliverable') {
    return '下载文件';
  }

  if (props.artifact.format === 'docx') {
    return '下载教案';
  }

  if (props.artifact.format === 'html') {
    return '下载互动游戏';
  }

  return '下载演示文件';
});

const kindLabel = computed(() => {
  if (props.artifact.kind === 'outline') {
    return '已生成大纲';
  }

  if (props.artifact.kind === 'slides') {
    return '已生成逐页内容';
  }

  if (props.artifact.kind === 'deliverable') {
    if (props.artifact.format === 'docx') {
      return '教案文件';
    }

    if (props.artifact.format === 'html') {
      return '互动游戏';
    }

    return '演示文件';
  }

  return '局部修改结果';
});

const badgeLabel = computed(() => {
  if (props.artifact.kind === 'outline') {
    return `${props.artifact.items.length} 页结构`;
  }

  if (props.artifact.kind === 'slides') {
    return `${props.artifact.slides.length} 页内容`;
  }

  if (props.artifact.kind === 'deliverable') {
    return props.artifact.format === 'pptx' ? `${props.artifact.slideCount} 页 · ${formatLabel.value}` : formatLabel.value;
  }

  return `${props.artifact.changes.length} 项修改`;
});

function getOutlineSelection(item: SlideOutlineItem) {
  return studio.createOutlineSelection(item);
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

function downloadDeliverable() {
  if (props.artifact.kind !== 'deliverable') {
    return;
  }

  void studio.downloadDeckFile(deliverableDownloadUrl.value || undefined, props.artifact.fileName, props.artifact.format);
}

function previewDeliverable() {
  if (props.artifact.kind !== 'deliverable') {
    return;
  }

  if (deliverablePreviewUrl.value) {
    studio.openPreviewCanvas(undefined, {
      previewUrl: deliverablePreviewUrl.value,
      title: displayFileName.value || props.artifact.title,
      downloadUrl: deliverableDownloadUrl.value || undefined,
      fileName: props.artifact.fileName,
      format: props.artifact.format,
    });
    return;
  }

  studio.openPreviewCanvas();
}
</script>

<style scoped>
.context-selectable {
  transition:
    transform 180ms ease,
    border-color 180ms ease,
    background-color 180ms ease,
    box-shadow 180ms ease;
}

.context-selectable:hover {
  transform: translateY(-1px);
  border-color: rgba(20, 20, 20, 0.18);
  background: rgba(255, 255, 255, 0.98);
}

.context-selectable-active {
  border-color: rgba(20, 20, 20, 0.22);
  background: rgba(20, 20, 20, 0.05);
  box-shadow: inset 0 0 0 1px rgba(20, 20, 20, 0.06);
}

.context-selectable-active:hover {
  background: rgba(20, 20, 20, 0.06);
}
</style>
