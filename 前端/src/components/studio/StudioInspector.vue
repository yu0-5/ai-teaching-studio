<template>
  <aside
    class="relative isolate h-full min-h-0 shrink-0 overflow-hidden rounded-[22px] border border-black/8 bg-white/82 shadow-[0_10px_30px_rgba(15,23,42,0.06)] backdrop-blur-xl transition-[width,transform,box-shadow,background-color,border-color] duration-500 ease-[cubic-bezier(0.22,1,0.36,1)]"
    :class="isInspectorCollapsed ? 'w-[74px]' : 'w-[348px]'"
  >
    <div class="pointer-events-none absolute inset-0 overflow-hidden">
      <div
        class="absolute rounded-full bg-[radial-gradient(circle,rgba(255,255,255,0.78)_0%,rgba(255,255,255,0)_72%)] blur-2xl transition-all duration-700 ease-[cubic-bezier(0.22,1,0.36,1)]"
        :class="isInspectorCollapsed ? 'right-2 top-4 h-16 w-16 opacity-65' : 'right-[-48px] top-10 h-36 w-36 opacity-100'"
      />
      <div
        class="absolute inset-y-4 left-0 w-px bg-gradient-to-b from-transparent via-black/10 to-transparent transition-opacity duration-500"
        :class="isInspectorCollapsed ? 'opacity-0' : 'opacity-100'"
      />
    </div>

    <Transition name="inspector-shell" mode="out-in">
      <div
        v-if="isInspectorCollapsed"
        key="collapsed"
        class="relative z-10 flex h-full w-full flex-col items-center px-2 py-3"
      >
        <button
          class="flex h-10 w-10 items-center justify-center rounded-xl text-black/52 transition hover:bg-black/[0.05] hover:text-black"
          title="展开结构栏"
          type="button"
          @click="studio.toggleInspectorCollapsed()"
        >
          <AppIcon class="h-5 w-5 rotate-180 transition-transform duration-500" name="sidebar-right" />
        </button>

        <div class="my-4 h-px w-8 bg-black/8" />

        <div class="flex w-full flex-col gap-2 px-1">
          <button
            v-for="section in anchorGroups"
            :key="section.id"
            class="relative flex h-10 w-full items-center justify-center rounded-xl text-black/56 transition hover:bg-black/[0.05] hover:text-black"
            :title="getSectionMeta(section.id, section.meta)"
            type="button"
            @click="handleCollapsedSectionClick(section.id)"
          >
            <AppIcon class="h-5 w-5" :name="getSectionIcon(section.id)" />
            <span
              v-if="getSectionSelectionCount(section.id)"
              class="absolute right-1.5 top-1.5 min-w-[16px] rounded-full bg-black px-1.5 py-0.5 text-[9px] font-medium leading-none text-white"
            >
              {{ getSectionSelectionBadge(section.id) }}
            </span>
          </button>
        </div>
      </div>

      <div
        v-else
        key="expanded"
        class="relative z-10 flex h-full min-h-0 flex-col p-3"
      >
        <div class="flex items-center justify-between gap-3 px-1 pb-3">
          <div class="flex items-center gap-3">
            <div class="flex h-10 w-10 items-center justify-center rounded-xl bg-black text-white shadow-[0_10px_24px_rgba(15,23,42,0.14)]">
              <AppIcon class="h-5 w-5" name="layers" />
            </div>

            <div>
              <div class="text-[11px] uppercase tracking-[0.22em] text-black/34">
                结构导航
              </div>
              <div class="mt-1 text-base font-semibold tracking-[-0.02em] text-black/82">
                结构导航
              </div>
            </div>
          </div>

          <button
            class="flex h-10 w-10 items-center justify-center rounded-xl text-black/50 transition hover:bg-black/[0.05] hover:text-black"
            title="收起结构栏"
            type="button"
            @click="studio.toggleInspectorCollapsed()"
          >
            <AppIcon class="h-5 w-5 transition-transform duration-500" name="sidebar-right" />
          </button>
        </div>

        <div class="rounded-[18px] border border-black/10 bg-black/[0.03] p-3">
          <div class="flex items-center gap-2 text-xs text-black/52">
            <AppIcon class="h-4 w-4" name="sparkles" />
            已与当前聊天结果联动
          </div>
          <div class="mt-2 text-sm leading-6 text-black/56">
            {{ inspectorLeadText }}
          </div>
        </div>

        <div class="mt-4 min-h-0 flex-1 overflow-y-auto pr-1">
          <div>
            <div class="flex items-center justify-between px-1">
              <div class="text-[11px] uppercase tracking-[0.22em] text-black/34">
                对话锚点
              </div>
              <span class="rounded-full bg-black/[0.05] px-2.5 py-1 text-[10px] text-black/44">
                {{ chatSections.length }}
              </span>
            </div>

            <div class="mt-2 space-y-2">
              <div
                v-for="section in anchorGroups"
                :key="section.id"
                class="overflow-hidden rounded-[20px] border transition-[border-color,background-color,box-shadow] duration-300"
                :class="isSectionExpandable(section.id) && isSectionExpanded(section.id)
                  ? 'border-black/10 bg-black/[0.03] shadow-[0_8px_24px_rgba(15,23,42,0.04)]'
                  : 'border-transparent bg-transparent'"
              >
                <button
                  class="flex w-full items-center gap-3 rounded-[18px] px-3 py-3 text-left text-black/68 transition hover:bg-black/[0.03] hover:text-black"
                  type="button"
                  @click="handleSectionClick(section.id)"
                >
                  <span class="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-black/[0.05] text-black/52">
                    <AppIcon class="h-4 w-4" :name="getSectionIcon(section.id)" />
                  </span>

                  <div class="min-w-0 flex-1">
                    <div class="text-sm font-medium text-black/80">
                      {{ section.label }}
                    </div>
                    <div class="mt-1 text-xs text-black/44">
                      {{ getSectionMeta(section.id, section.meta) }}
                    </div>
                  </div>

                  <div class="flex shrink-0 items-center gap-2">
                    <span
                      v-if="getSectionSelectionCount(section.id)"
                      class="rounded-full bg-white px-2.5 py-1 text-[10px] text-black/52"
                    >
                      {{ getSectionSelectionCount(section.id) }}
                    </span>
                    <AppIcon
                      class="h-4 w-4 text-black/28 transition-transform duration-300"
                      :class="isSectionExpandable(section.id) && isSectionExpanded(section.id) ? 'rotate-90' : 'rotate-0'"
                      name="chevron-right"
                    />
                  </div>
                </button>

                <div
                  class="grid transition-all duration-300 ease-out"
                  :class="isSectionExpandable(section.id) && isSectionExpanded(section.id) ? 'grid-rows-[1fr] opacity-100' : 'grid-rows-[0fr] opacity-0'"
                >
                  <div class="overflow-hidden">
                    <div class="border-t border-black/8 px-3 pb-3 pt-2">
                      <div class="mb-2 text-[10px] leading-5 text-black/40">
                        {{ getSectionSelectionHint(section.id) }}
                      </div>

                      <div
                        v-if="!isSlidesSection(section.id)"
                        class="space-y-2"
                      >
                        <div
                          v-for="(selection, index) in section.selections"
                          :key="selection.id"
                          :ref="(element) => setSelectionCardRef(selection.id, element)"
                          class="rounded-[16px] border px-3 py-3 shadow-[0_8px_18px_rgba(15,23,42,0.03)] transition-[border-color,box-shadow,background-color] duration-200"
                          :class="isSelectionConfirmed(selection)
                            ? 'border-emerald-200 bg-[rgba(242,250,245,0.92)] shadow-[0_10px_22px_rgba(16,185,129,0.08)]'
                            : hasSelectionInstruction(selection)
                              ? 'border-[#ead5ab] bg-[rgba(255,250,239,0.92)]'
                            : focusComposerSelectionId === selection.id
                              ? 'border-black/16 bg-white shadow-[0_10px_24px_rgba(15,23,42,0.08)]'
                              : 'border-black/10 bg-white'"
                        >
                          <div class="flex items-start gap-2.5">
                            <button
                              class="group min-w-0 flex-1 text-left"
                              type="button"
                              @click="handleSelectionFocus(selection)"
                            >
                              <div class="flex items-start gap-3">
                                <span class="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-black text-[11px] font-medium text-white">
                                  {{ index + 1 }}
                                </span>

                                <div class="min-w-0 flex-1">
                                  <div class="flex items-start justify-between gap-3">
                                    <div class="truncate text-sm font-medium text-black/80 group-hover:text-black">
                                      {{ getSelectionLabel(selection) }}
                                    </div>
                                    <AppIcon class="mt-0.5 h-4 w-4 shrink-0 text-black/24 transition group-hover:translate-x-0.5 group-hover:text-black/42" name="chevron-right" />
                                  </div>
                                  <div
                                    class="mt-1 truncate whitespace-nowrap text-[11px] text-black/46"
                                    :title="selection.text"
                                  >
                                    {{ getSelectionPreview(selection.text) }}
                                  </div>
                                </div>
                              </div>
                            </button>

                            <div class="flex shrink-0 items-center gap-1.5">
                              <span
                                v-if="isSelectionConfirmed(selection)"
                                class="rounded-full border border-emerald-200 bg-emerald-50 px-2 py-1 text-[10px] text-emerald-700"
                              >
                                {{ getSelectionStatusLabel(selection) }}
                              </span>

                              <button
                                v-else-if="canConfirmSelection(selection)"
                                class="rounded-full border border-black/10 bg-white px-2.5 py-1 text-[10px] text-black/62 transition hover:bg-black hover:text-white"
                                type="button"
                                @click="handleSelectionInstructionConfirm(selection.id)"
                              >
                                确认
                              </button>

                              <button
                                class="flex h-7 w-7 shrink-0 items-center justify-center rounded-full border border-black/10 text-black/40 transition hover:bg-black hover:text-white"
                                type="button"
                                @click="studio.removeComposerSelection(selection.id)"
                              >
                                ×
                              </button>
                            </div>
                          </div>

                          <textarea
                            :ref="(element) => setSelectionTextareaRef(selection.id, element)"
                            class="mt-3 h-10 min-h-[40px] w-full resize-none overflow-hidden rounded-[14px] border px-3 py-2 text-[12px] leading-5 text-black/70 outline-none placeholder:text-black/30"
                            :class="isSelectionConfirmed(selection)
                              ? 'border-emerald-200 bg-white focus:border-emerald-300'
                              : 'border-black/10 bg-[#f8f8f5] focus:border-black/18 focus:bg-white'"
                            :placeholder="getSelectionInstructionPlaceholder(getSelectionLabel(selection))"
                            rows="1"
                            :value="selection.instruction ?? ''"
                            @keydown.ctrl.enter.prevent="handleSelectionInstructionConfirm(selection.id)"
                            @keydown.meta.enter.prevent="handleSelectionInstructionConfirm(selection.id)"
                            @input="handleSelectionInstructionInput(selection.id, $event)"
                          />
                        </div>
                      </div>

                      <div
                        v-else
                        class="space-y-1.5"
                      >
                        <div
                          v-for="item in slideGroups"
                          :key="item.id"
                          class="overflow-hidden rounded-[18px] border transition-[border-color,background-color,box-shadow] duration-300"
                          :class="item.selections.length || isSlideExpanded(item.id)
                            ? 'border-black/10 bg-white shadow-[0_8px_18px_rgba(15,23,42,0.03)]'
                            : 'border-black/8 bg-white/70'"
                        >
                          <button
                            class="flex w-full items-start gap-3 rounded-[16px] px-3 py-3 text-left text-black/68 transition hover:bg-black/[0.03] hover:text-black"
                            type="button"
                            @click="handleSlideClick(item.id)"
                          >
                            <span class="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-black/[0.05] text-[11px] font-medium text-black/62">
                              {{ getSlideNumber(item.label) }}
                            </span>

                            <div class="min-w-0 flex-1">
                              <div class="truncate text-sm font-medium text-black/80">
                                {{ getSlideTitle(item.label) }}
                              </div>
                              <div class="mt-1 flex items-center gap-1.5 text-[11px] text-black/42">
                                <AppIcon class="h-3.5 w-3.5" name="clock" />
                                {{ getSlideMeta(item) }}
                              </div>
                            </div>

                            <div class="flex shrink-0 items-center gap-2">
                              <span
                                v-if="item.selections.length"
                                class="rounded-full bg-black/[0.05] px-2.5 py-1 text-[10px] text-black/52"
                              >
                                {{ item.selections.length }}
                              </span>
                              <AppIcon
                                class="mt-1 h-4 w-4 shrink-0 text-black/28 transition-transform duration-300"
                                :class="item.selections.length && isSlideExpanded(item.id) ? 'rotate-90' : 'rotate-0'"
                                name="chevron-right"
                              />
                            </div>
                          </button>

                          <div
                            class="grid transition-all duration-300 ease-out"
                            :class="item.selections.length && isSlideExpanded(item.id) ? 'grid-rows-[1fr] opacity-100' : 'grid-rows-[0fr] opacity-0'"
                          >
                            <div class="overflow-hidden">
                              <div class="border-t border-black/8 px-3 pb-3 pt-2">
                                <div class="mb-2 text-[10px] leading-5 text-black/40">
                                  这一页的圈选元素会收在这里，展开后可逐项补要求。
                                </div>

                                <div class="space-y-2">
                                  <div
                                    v-for="(selection, index) in item.selections"
                                    :key="selection.id"
                                    :ref="(element) => setSelectionCardRef(selection.id, element)"
                                    class="rounded-[16px] border px-3 py-3 shadow-[0_8px_18px_rgba(15,23,42,0.03)] transition-[border-color,box-shadow,background-color] duration-200"
                                    :class="isSelectionConfirmed(selection)
                                      ? 'border-emerald-200 bg-[rgba(242,250,245,0.92)] shadow-[0_10px_22px_rgba(16,185,129,0.08)]'
                                      : hasSelectionInstruction(selection)
                                        ? 'border-[#ead5ab] bg-[rgba(255,250,239,0.92)]'
                                      : focusComposerSelectionId === selection.id
                                        ? 'border-black/16 bg-white shadow-[0_10px_24px_rgba(15,23,42,0.08)]'
                                        : 'border-black/10 bg-[#f8f8f5]'"
                                  >
                                    <div class="flex items-start gap-2.5">
                                      <button
                                        class="group min-w-0 flex-1 text-left"
                                        type="button"
                                        @click="handleSelectionFocus(selection)"
                                      >
                                        <div class="flex items-start gap-3">
                                          <span class="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-black text-[11px] font-medium text-white">
                                            {{ index + 1 }}
                                          </span>

                                          <div class="min-w-0 flex-1">
                                            <div class="flex items-start justify-between gap-3">
                                              <div class="truncate text-sm font-medium text-black/80 group-hover:text-black">
                                                {{ getSelectionLabel(selection, true) }}
                                              </div>
                                              <AppIcon class="mt-0.5 h-4 w-4 shrink-0 text-black/24 transition group-hover:translate-x-0.5 group-hover:text-black/42" name="chevron-right" />
                                            </div>
                                            <div
                                              class="mt-1 truncate whitespace-nowrap text-[11px] text-black/46"
                                              :title="selection.text"
                                            >
                                              {{ getSelectionPreview(selection.text) }}
                                            </div>
                                          </div>
                                        </div>
                                      </button>

                                      <div class="flex shrink-0 items-center gap-1.5">
                                        <span
                                          v-if="isSelectionConfirmed(selection)"
                                          class="rounded-full border border-emerald-200 bg-emerald-50 px-2 py-1 text-[10px] text-emerald-700"
                                        >
                                          {{ getSelectionStatusLabel(selection) }}
                                        </span>

                                        <button
                                          v-else-if="canConfirmSelection(selection)"
                                          class="rounded-full border border-black/10 bg-white px-2.5 py-1 text-[10px] text-black/62 transition hover:bg-black hover:text-white"
                                          type="button"
                                          @click="handleSelectionInstructionConfirm(selection.id)"
                                        >
                                          确认
                                        </button>

                                        <button
                                          class="flex h-7 w-7 shrink-0 items-center justify-center rounded-full border border-black/10 text-black/40 transition hover:bg-black hover:text-white"
                                          type="button"
                                          @click="studio.removeComposerSelection(selection.id)"
                                        >
                                          ×
                                        </button>
                                      </div>
                                    </div>

                                    <textarea
                                      :ref="(element) => setSelectionTextareaRef(selection.id, element)"
                                      class="mt-3 h-10 min-h-[40px] w-full resize-none overflow-hidden rounded-[14px] border px-3 py-2 text-[12px] leading-5 text-black/70 outline-none placeholder:text-black/30"
                                      :class="isSelectionConfirmed(selection)
                                        ? 'border-emerald-200 bg-white focus:border-emerald-300'
                                        : 'border-black/10 bg-white focus:border-black/18'"
                                      :placeholder="getSelectionInstructionPlaceholder(getSelectionLabel(selection, true))"
                                      rows="1"
                                      :value="selection.instruction ?? ''"
                                      @keydown.ctrl.enter.prevent="handleSelectionInstructionConfirm(selection.id)"
                                      @keydown.meta.enter.prevent="handleSelectionInstructionConfirm(selection.id)"
                                      @input="handleSelectionInstructionInput(selection.id, $event)"
                                    />
                                  </div>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </aside>
</template>

<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue';
import type { ComponentPublicInstance } from 'vue';
import { storeToRefs } from 'pinia';

import AppIcon from '@/components/shared/AppIcon.vue';
import { useStudioStore } from '@/stores/studio';
import type { ComposerSelection } from '@/types/studio';

const studio = useStudioStore();
const {
  chatSections,
  composerSelections,
  focusComposerSelectionId,
  focusComposerSelectionRequestKey,
  isInspectorCollapsed,
  slideNavigation,
} = storeToRefs(studio);

const outlineSectionId = computed(() => chatSections.value.find((section) => section.id.includes('outline'))?.id ?? 'outline-current');
const slidesSectionId = computed(() => chatSections.value.find((section) => section.id.includes('slides'))?.id ?? 'slides-current');
const revisionSectionId = computed(() => chatSections.value.find((section) => section.id.includes('revision'))?.id ?? 'revision-latest');
const expandedAnchorIds = ref<string[]>([]);
const expandedSlideIds = ref<string[]>([]);
const selectionCardRefs = new Map<string, HTMLElement>();
const selectionTextareaRefs = new Map<string, HTMLTextAreaElement>();

const anchorGroups = computed(() =>
  chatSections.value.map((section) => ({
    ...section,
    selections: composerSelections.value.filter((selection) =>
      !isSlideSelection(selection) && resolveAnchorGroupId(selection) === section.id),
  })),
);

const slideGroups = computed(() =>
  slideNavigation.value.map((item) => ({
    ...item,
    selections: composerSelections.value.filter((selection) => resolveSlideGroupId(selection) === item.id),
  })),
);

const inspectorLeadText = computed(() => (
  composerSelections.value.length
    ? '这里会把结构锚点和当前待修改元素合并在同一层导航里。大纲里的选择挂到大纲总览，逐页内容里的选择直接挂到对应页。'
    : '这里会像侧边历史栏一样，把结构锚点和逐页页面整理成可直接跳转的入口。'
));

watch(
  anchorGroups,
  (nextGroups, previousGroups) => {
    const previousCountMap = new Map((previousGroups ?? []).map((group) => [group.id, group.selections.length]));
    const nextExpanded = new Set(
      expandedAnchorIds.value.filter((id) =>
        id === slidesSectionId.value || nextGroups.some((group) => group.id === id && group.selections.length)),
    );

    nextGroups.forEach((group) => {
      const previousCount = previousCountMap.get(group.id) ?? 0;

      if (group.selections.length > previousCount) {
        nextExpanded.add(group.id);
      }
    });

    expandedAnchorIds.value = [...nextExpanded];
  },
  { immediate: true },
);

watch(
  [focusComposerSelectionId, focusComposerSelectionRequestKey],
  async ([selectionId]) => {
    if (!selectionId) {
      return;
    }

    const selection = composerSelections.value.find((item) => item.id === selectionId);

    if (!selection) {
      return;
    }

    if (isSlideSelection(selection)) {
      const slideGroupId = resolveSlideGroupId(selection);

      if (!expandedAnchorIds.value.includes(slidesSectionId.value)) {
        expandedAnchorIds.value = [...expandedAnchorIds.value, slidesSectionId.value];
      }

      if (slideGroupId && !expandedSlideIds.value.includes(slideGroupId)) {
        expandedSlideIds.value = [...expandedSlideIds.value, slideGroupId];
      }
    } else {
      const sectionId = resolveAnchorGroupId(selection);

      if (!expandedAnchorIds.value.includes(sectionId)) {
        expandedAnchorIds.value = [...expandedAnchorIds.value, sectionId];
      }
    }

    await nextTick();
    await nextTick();
    focusSelectionEditor(selectionId);
  },
  { flush: 'post' },
);

watch(
  slideGroups,
  (nextGroups, previousGroups) => {
    const previousCountMap = new Map((previousGroups ?? []).map((group) => [group.id, group.selections.length]));
    const nextExpanded = new Set(
      expandedSlideIds.value.filter((id) => nextGroups.some((group) => group.id === id && group.selections.length)),
    );

    nextGroups.forEach((group) => {
      const previousCount = previousCountMap.get(group.id) ?? 0;

      if (group.selections.length > previousCount) {
        nextExpanded.add(group.id);
      }
    });

    expandedSlideIds.value = [...nextExpanded];

    const hasNewSlideSelection = nextGroups.some((group) => group.selections.length > (previousCountMap.get(group.id) ?? 0));

    if (hasNewSlideSelection && !expandedAnchorIds.value.includes(slidesSectionId.value)) {
      expandedAnchorIds.value = [...expandedAnchorIds.value, slidesSectionId.value];
    }
  },
  { immediate: true },
);

watch(
  () => composerSelections.value.map((item) => `${item.id}:${item.instruction ?? ''}`).join('|'),
  async () => {
    await nextTick();
    selectionTextareaRefs.forEach((element) => resizeSelectionTextarea(element));
  },
  { immediate: true },
);

function getSectionIcon(sectionId: string): 'outline' | 'layers' | 'wand' {
  if (sectionId.includes('outline')) {
    return 'outline';
  }

  if (sectionId.includes('slides')) {
    return 'layers';
  }

  return 'wand';
}

function isSlidesSection(sectionId: string) {
  return sectionId === slidesSectionId.value;
}

function isSlideSelection(selection: ComposerSelection) {
  return selection.anchorId.startsWith('slide-') || selection.kind.startsWith('slide-');
}

function resolveAnchorGroupId(selection: ComposerSelection) {
  if (selection.kind === 'outline-summary') {
    return outlineSectionId.value;
  }

  return revisionSectionId.value;
}

function resolveSlideGroupId(selection: ComposerSelection) {
  if (!isSlideSelection(selection)) {
    return '';
  }

  if (selection.anchorId.startsWith('slide-')) {
    return selection.anchorId;
  }

  return typeof selection.slideId === 'number' ? `slide-${selection.slideId}` : '';
}

function getSectionSelectionCount(sectionId: string) {
  if (isSlidesSection(sectionId)) {
    return slideGroups.value.reduce((total, item) => total + item.selections.length, 0);
  }

  return anchorGroups.value.find((section) => section.id === sectionId)?.selections.length ?? 0;
}

function getSlideSelectionCount(slideId: string) {
  return slideGroups.value.find((item) => item.id === slideId)?.selections.length ?? 0;
}

function getSectionSelectionBadge(sectionId: string) {
  const count = getSectionSelectionCount(sectionId);

  return count > 9 ? '9+' : String(count);
}

function getSectionMeta(sectionId: string, meta: string) {
  const count = getSectionSelectionCount(sectionId);

  if (isSlidesSection(sectionId)) {
    return count ? `${meta} · ${count} 项待改` : meta;
  }

  return count ? `${meta} · ${count} 项待改` : meta;
}

function getSectionSelectionHint(sectionId: string) {
  if (sectionId === outlineSectionId.value) {
    return '这里收纳从课件大纲里圈选的块。';
  }

  if (isSlidesSection(sectionId)) {
    return '这里直接按页展开逐页内容，点开后可继续补充这页的圈选要求。';
  }

  return '这里收纳局部修改结果相关的待处理内容。';
}

function isSectionExpandable(sectionId: string) {
  return isSlidesSection(sectionId) || getSectionSelectionCount(sectionId) > 0;
}

function isSectionExpanded(sectionId: string) {
  return expandedAnchorIds.value.includes(sectionId);
}

function isSlideExpanded(slideId: string) {
  return expandedSlideIds.value.includes(slideId);
}

function toggleSectionExpanded(sectionId: string) {
  expandedAnchorIds.value = isSectionExpanded(sectionId)
    ? expandedAnchorIds.value.filter((id) => id !== sectionId)
    : [...expandedAnchorIds.value, sectionId];
}

function toggleSlideExpanded(slideId: string) {
  expandedSlideIds.value = isSlideExpanded(slideId)
    ? expandedSlideIds.value.filter((id) => id !== slideId)
    : [...expandedSlideIds.value, slideId];
}

function handleSectionClick(sectionId: string) {
  studio.focusAnchor(sectionId);

  if (!isSectionExpandable(sectionId)) {
    return;
  }

  toggleSectionExpanded(sectionId);
}

function handleCollapsedSectionClick(sectionId: string) {
  studio.focusAnchor(sectionId);

  if (!isSectionExpandable(sectionId)) {
    return;
  }

  studio.toggleInspectorCollapsed();

  if (!isSectionExpanded(sectionId)) {
    expandedAnchorIds.value = [...expandedAnchorIds.value, sectionId];
  }
}

function handleSlideClick(slideId: string) {
  studio.focusAnchor(slideId);

  if (!getSlideSelectionCount(slideId)) {
    return;
  }

  toggleSlideExpanded(slideId);
}

function handleSelectionFocus(selection: ComposerSelection) {
  studio.focusAnchor(selection.anchorId);
}

function getSlideNumber(label: string) {
  const match = label.match(/^(\d+)/);

  return match?.[1] ?? '页';
}

function getSlideTitle(label: string) {
  return label.replace(/^\d+\.\s*/, '');
}

function getSlideMeta(item: { id: string; meta: string }) {
  return item.meta;
}

function getSelectionLabel(selection: ComposerSelection, omitSlidePrefix = false) {
  if (!omitSlidePrefix) {
    return selection.label;
  }

  if (!isSlideSelection(selection)) {
    return selection.label;
  }

  return selection.label.replace(/^第\s*\d+\s*页\s*·\s*/, '');
}

function getSelectionPreview(text: string) {
  return text.replace(/\s+/g, ' ').trim();
}

function getSelectionInstructionPlaceholder(label: string) {
  return `补充“${label}”的要求，如：更口语化 / 更简洁`;
}

function hasSelectionInstruction(selection: ComposerSelection) {
  return Boolean(selection.instruction?.trim());
}

function isSelectionConfirmed(selection: ComposerSelection) {
  return hasSelectionInstruction(selection) && Boolean(selection.instructionConfirmed);
}

function getSelectionStatusLabel(selection: ComposerSelection) {
  return isSelectionConfirmed(selection) ? '已确认' : '待确认';
}

function canConfirmSelection(selection: ComposerSelection) {
  return hasSelectionInstruction(selection) && !isSelectionConfirmed(selection);
}

function resizeSelectionTextarea(element: HTMLTextAreaElement) {
  element.style.height = '40px';
  element.style.height = `${Math.max(40, element.scrollHeight)}px`;
}

function setSelectionCardRef(selectionId: string, element: Element | ComponentPublicInstance | null) {
  const card = element instanceof HTMLElement
    ? element
    : element && '$el' in element && element.$el instanceof HTMLElement
      ? element.$el
      : null;

  if (!card) {
    selectionCardRefs.delete(selectionId);
    return;
  }

  selectionCardRefs.set(selectionId, card);
}

function focusSelectionEditor(selectionId: string) {
  const card = selectionCardRefs.get(selectionId);

  card?.scrollIntoView({
    block: 'center',
    behavior: 'smooth',
  });

  const textarea = selectionTextareaRefs.get(selectionId);

  if (!textarea) {
    return;
  }

  textarea.focus();
  const end = textarea.value.length;
  textarea.setSelectionRange(end, end);
  textarea.scrollIntoView({
    block: 'nearest',
    behavior: 'smooth',
  });
}

function setSelectionTextareaRef(selectionId: string, element: Element | ComponentPublicInstance | null) {
  const textarea = element instanceof HTMLTextAreaElement
    ? element
    : element && '$el' in element && element.$el instanceof HTMLTextAreaElement
      ? element.$el
      : null;

  if (!textarea) {
    selectionTextareaRefs.delete(selectionId);
    return;
  }

  selectionTextareaRefs.set(selectionId, textarea);
  resizeSelectionTextarea(textarea);
}

function handleSelectionInstructionInput(selectionId: string, event: Event) {
  const target = event.target as HTMLTextAreaElement;
  resizeSelectionTextarea(target);
  studio.updateComposerSelectionInstruction(selectionId, target.value);
}

function handleSelectionInstructionConfirm(selectionId: string) {
  studio.confirmComposerSelectionInstruction(selectionId);
  focusSelectionEditor(selectionId);
}
</script>

<style scoped>
.inspector-shell-enter-active,
.inspector-shell-leave-active {
  transition:
    opacity 260ms ease,
    transform 460ms cubic-bezier(0.22, 1, 0.36, 1),
    filter 460ms ease;
}

.inspector-shell-enter-from,
.inspector-shell-leave-to {
  opacity: 0;
  filter: blur(8px);
}

.inspector-shell-enter-from {
  transform: translateX(14px) scale(0.985);
}

.inspector-shell-leave-to {
  transform: translateX(-10px) scale(0.985);
}
</style>
