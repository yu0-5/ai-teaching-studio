<template>
  <aside
    class="relative isolate hidden h-full min-h-0 shrink-0 overflow-hidden rounded-[22px] border border-black/8 bg-white/82 shadow-[0_10px_30px_rgba(15,23,42,0.06)] backdrop-blur-xl transition-[width,transform,box-shadow,background-color,border-color] duration-500 ease-[cubic-bezier(0.22,1,0.36,1)] md:flex"
    :class="isSidebarCollapsed ? 'w-[74px]' : 'w-[286px]'"
  >
    <div class="pointer-events-none absolute inset-0 overflow-hidden">
      <div
        class="absolute rounded-full bg-[radial-gradient(circle,rgba(255,255,255,0.78)_0%,rgba(255,255,255,0)_72%)] blur-2xl transition-all duration-700 ease-[cubic-bezier(0.22,1,0.36,1)]"
        :class="isSidebarCollapsed ? 'left-2 top-4 h-16 w-16 opacity-65' : '-left-10 top-10 h-36 w-36 opacity-100'"
      />
      <div
        class="absolute inset-y-4 right-0 w-px bg-gradient-to-b from-transparent via-black/10 to-transparent transition-opacity duration-500"
        :class="isSidebarCollapsed ? 'opacity-0' : 'opacity-100'"
      />
    </div>

    <Transition name="sidebar-shell" mode="out-in">
      <div
        v-if="isSidebarCollapsed"
        key="collapsed"
        class="relative z-10 flex h-full w-full flex-col items-center px-2 py-3"
      >
      <div class="flex flex-col items-center gap-2">
        <button
          class="flex h-10 w-10 items-center justify-center rounded-xl text-black/52 transition hover:bg-black/[0.05] hover:text-black"
          title="展开边栏"
          type="button"
          @click="studio.toggleSidebarCollapsed()"
        >
          <AppIcon class="h-5 w-5 rotate-180 transition-transform duration-500" name="sidebar-left" />
        </button>

        <button
          class="flex h-10 w-10 items-center justify-center rounded-xl text-black/52 transition hover:bg-black/[0.05] hover:text-black"
          title="新建对话"
          type="button"
          @click="studio.resetWorkspace()"
        >
          <AppIcon class="h-5 w-5" name="edit" />
        </button>

        <button
          class="flex h-10 w-10 items-center justify-center rounded-xl text-black/52 transition hover:bg-black/[0.05] hover:text-black"
          title="搜索历史"
          type="button"
          @click="openSidebarSearch()"
        >
          <AppIcon class="h-5 w-5" name="search" />
        </button>
      </div>

      <div class="my-4 h-px w-8 bg-black/8" />

      <div class="flex w-full flex-1 flex-col gap-2 overflow-y-auto px-1">
        <button
          v-for="deck in railDecks"
          :key="deck.id"
          class="flex h-10 w-full items-center justify-center rounded-xl text-[11px] font-medium transition"
          :class="deck.id === selectedDeckId ? 'bg-black text-white shadow-[0_10px_18px_rgba(15,23,42,0.18)]' : 'text-black/58 hover:bg-black/[0.05] hover:text-black/78'"
          :title="deck.title"
          type="button"
          @click="studio.selectDeck(deck.id)"
        >
          {{ getDeckMonogram(deck.title) }}
        </button>

        <div v-if="!railDecks.length" class="px-1 text-center text-[10px] text-black/28">
          无记录
        </div>
      </div>

      <div class="mt-4 flex flex-col items-center gap-2">
        <RouterLink
          class="flex h-10 w-10 items-center justify-center rounded-xl text-black/52 transition hover:bg-black/[0.05] hover:text-black"
          title="模板库"
          to="/templates"
        >
          <AppIcon class="h-5 w-5" name="grid" />
        </RouterLink>

        <RouterLink
          class="flex h-10 w-10 items-center justify-center rounded-xl text-black/52 transition hover:bg-black/[0.05] hover:text-black"
          title="个人信息"
          to="/profile"
        >
          <AppIcon class="h-5 w-5" name="user" />
        </RouterLink>
      </div>
      </div>

      <div
        v-else
        key="expanded"
        class="relative z-10 flex h-full w-full min-h-0 flex-col p-3"
      >
      <div class="flex items-center justify-between gap-3 px-1 pb-3">
        <div class="flex items-center gap-3">
          <div class="flex h-10 w-10 items-center justify-center rounded-xl bg-black text-white shadow-[0_10px_24px_rgba(15,23,42,0.14)]">
            <AppIcon class="h-5 w-5" name="sparkles" />
          </div>

          <div>
            <div class="text-[11px] uppercase tracking-[0.22em] text-black/34">
              工作台
            </div>
            <div class="mt-1 text-base font-semibold tracking-[-0.02em] text-black/82">
              教学课件工作台
            </div>
          </div>
        </div>

        <button
          class="flex h-10 w-10 items-center justify-center rounded-xl text-black/50 transition hover:bg-black/[0.05] hover:text-black"
          title="收起边栏"
          type="button"
          @click="studio.toggleSidebarCollapsed()"
        >
          <AppIcon class="h-5 w-5 transition-transform duration-500" name="sidebar-left" />
        </button>
      </div>

      <div class="grid shrink-0 gap-2">
        <button
          class="flex items-center gap-3 rounded-[15px] bg-black px-4 py-2.5 text-[13px] font-medium text-white shadow-[0_12px_24px_rgba(15,23,42,0.14)] transition hover:scale-[1.01] active:scale-[0.99]"
          type="button"
          @click="studio.resetWorkspace()"
        >
          <AppIcon class="h-[18px] w-[18px]" name="edit" />
          新建对话
        </button>

        <label class="flex items-center gap-3 rounded-[15px] border border-black/10 bg-black/[0.03] px-3 py-2 transition focus-within:border-black/18 focus-within:bg-white">
          <AppIcon class="h-[18px] w-[18px] text-black/44" name="search" />
          <input
            ref="searchInput"
            v-model="historyQuery"
            class="w-full border-0 bg-transparent text-sm text-black/72 outline-none placeholder:text-black/34"
            placeholder="搜索历史课件"
            type="text"
          >
        </label>
      </div>

      <div class="mt-4 flex min-h-0 flex-1 flex-col overflow-hidden">
        <div class="flex shrink-0 items-center justify-between px-1">
          <div class="text-[11px] uppercase tracking-[0.22em] text-black/34">
            最近课件
          </div>
          <span class="rounded-full bg-black/[0.05] px-2.5 py-1 text-[10px] text-black/44">
            {{ filteredDecks.length }}
          </span>
        </div>

        <div
          v-if="selectedForDeletionCount"
          class="mt-2 flex shrink-0 items-center gap-2 rounded-[14px] border border-black/8 bg-white/76 px-2.5 py-2 text-[11px] text-black/54 shadow-sm"
        >
          <span class="min-w-0 flex-1 truncate">已选 {{ selectedForDeletionCount }} 个历史课件</span>
          <button
            class="rounded-full bg-black px-2.5 py-1 font-medium text-white transition hover:bg-black/82 disabled:cursor-not-allowed disabled:bg-black/30"
            type="button"
            :disabled="isDeletingDecks"
            @click="deleteMarkedDecks()"
          >
            {{ isDeletingDecks ? '删除中' : '删除' }}
          </button>
          <button
            class="rounded-full px-2 py-1 text-black/44 transition hover:bg-black/[0.05] hover:text-black/70"
            type="button"
            @click="clearDeletionSelection()"
          >
            取消
          </button>
        </div>

        <div class="sidebar-history-scroll mt-2 min-h-0 flex-1 space-y-1 overflow-y-auto pr-1.5">
          <div
            v-for="deck in filteredDecks"
            :key="deck.id"
            class="flex w-full items-start gap-2 overflow-hidden rounded-[15px] border px-2.5 py-2.5 text-left transition-colors duration-150"
            :class="[
              deck.id === selectedDeckId
                ? 'border-black bg-black text-white'
                : 'border-transparent text-black/68 hover:border-black/8 hover:bg-black/[0.03]',
              isDeckMarkedForDeletion(deck.id) ? 'ring-1 ring-inset ring-[#b89f68]/60' : '',
            ]"
            :aria-current="deck.id === selectedDeckId ? 'true' : undefined"
          >
            <button
              class="mt-1 flex h-5 w-5 shrink-0 items-center justify-center rounded-full border transition"
              :class="isDeckMarkedForDeletion(deck.id)
                ? deck.id === selectedDeckId
                  ? 'border-white/70 bg-white text-black'
                  : 'border-black bg-black text-white'
                : deck.id === selectedDeckId
                  ? 'border-white/32 text-white/45 hover:border-white/70 hover:text-white'
                  : 'border-black/16 text-transparent hover:border-black/42 hover:text-black/42'"
              :aria-pressed="isDeckMarkedForDeletion(deck.id)"
              :title="isDeckMarkedForDeletion(deck.id) ? '取消选择删除' : '选择删除'"
              type="button"
              @click="toggleDeletionSelection(deck.id)"
            >
              <span
                class="h-2 w-2 rounded-full transition"
                :class="isDeckMarkedForDeletion(deck.id) ? 'bg-current opacity-100' : 'bg-current opacity-0'"
              />
            </button>

            <button
              class="min-w-0 flex-1 overflow-hidden text-left"
              type="button"
              @click="studio.selectDeck(deck.id)"
            >
            <div class="flex min-w-0 items-start gap-2.5">
              <span
                class="mt-0.5 flex h-8 w-8 shrink-0 items-center justify-center rounded-[10px]"
                :class="deck.id === selectedDeckId ? 'bg-white/12 text-white' : 'bg-black/[0.05] text-black/48'"
              >
                <AppIcon class="h-3.5 w-3.5" name="file" />
              </span>

              <div class="min-w-0 flex-1 overflow-hidden">
                <div class="truncate text-[13px] font-medium leading-5">
                  {{ deck.title }}
                </div>

                <div
                  class="mt-0.5 flex items-center gap-1.5 text-[10.5px]"
                  :class="deck.id === selectedDeckId ? 'text-white/62' : 'text-black/42'"
                >
                  <span>{{ deck.subject }}</span>
                  <span
                    class="h-1 w-1 rounded-full"
                    :class="deck.id === selectedDeckId ? 'bg-white/30' : 'bg-black/16'"
                  />
                  <span>{{ deck.updatedAt }}</span>
                </div>

                <div class="mt-1.5 flex items-center justify-between gap-2">
                  <span
                    class="min-w-0 truncate text-[10.5px]"
                    :class="deck.id === selectedDeckId ? 'text-white/68' : 'text-black/46'"
                  >
                    {{ deck.focus }}
                  </span>
                  <span
                    class="shrink-0 rounded-full px-2 py-0.5 text-[10px]"
                    :class="deck.id === selectedDeckId ? 'bg-white/12 text-white/74' : 'bg-black/[0.05] text-black/44'"
                  >
                    {{ deck.slides }}
                  </span>
                </div>
              </div>
            </div>
            </button>
          </div>

          <div
            v-if="!filteredDecks.length"
            class="rounded-[18px] border border-dashed border-black/10 px-4 py-6 text-center text-sm text-black/42"
          >
            没有匹配的历史课件
          </div>
        </div>
      </div>

      <div class="mt-3 shrink-0 border-t border-black/8 pt-3">
        <div class="rounded-[16px] border border-black/10 bg-black/[0.03] p-2.5">
          <div class="flex items-start gap-2.5">
            <span class="flex h-8 w-8 shrink-0 items-center justify-center rounded-[10px] bg-white text-black/58 shadow-sm">
              <AppIcon class="h-4 w-4" name="grid" />
            </span>

            <div class="min-w-0 flex-1">
              <div class="text-[11px] uppercase tracking-[0.2em] text-black/34">
                当前模板
              </div>
              <div class="mt-1 truncate text-sm font-medium text-black/80">
                {{ activeTemplate.name }}
              </div>
              <div class="sidebar-template-description mt-1 text-[11px] leading-4 text-black/48">
                {{ activeTemplate.description }}
              </div>
            </div>
          </div>
        </div>

        <div class="mt-2.5 flex items-center gap-2.5 rounded-[16px] border border-black/10 bg-white/70 px-3 py-2.5">
          <div class="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-[#b89f68] text-[11px] font-medium text-white shadow-sm">
            课
          </div>

          <div class="min-w-0 flex-1">
            <div class="text-sm font-medium text-black/74">
              教学工作台
            </div>
            <div class="mt-1 truncate text-xs text-black/44">
              {{ workspaceSummary }}
            </div>
          </div>

          <div class="flex items-center gap-1">
            <RouterLink
              class="flex h-9 w-9 items-center justify-center rounded-xl text-black/50 transition hover:bg-black/[0.05] hover:text-black"
              title="模板库"
              to="/templates"
            >
              <AppIcon class="h-4 w-4" name="grid" />
            </RouterLink>

            <RouterLink
              class="flex h-9 w-9 items-center justify-center rounded-xl text-black/50 transition hover:bg-black/[0.05] hover:text-black"
              title="个人信息"
              to="/profile"
            >
              <AppIcon class="h-4 w-4" name="user" />
            </RouterLink>
          </div>
        </div>
      </div>
      </div>
    </Transition>
  </aside>
</template>

<script setup lang="ts">
import { computed, nextTick, ref } from 'vue';
import { storeToRefs } from 'pinia';
import { RouterLink } from 'vue-router';

import AppIcon from '@/components/shared/AppIcon.vue';
import { useStudioStore } from '@/stores/studio';

const studio = useStudioStore();
const {
  activeTemplate,
  conversationCount,
  hasStartedConversation,
  isSidebarCollapsed,
  lessonBrief,
  recentDecks,
  selectedDeckId,
} = storeToRefs(studio);

const historyQuery = ref('');
const searchInput = ref<HTMLInputElement | null>(null);
const deletionSelection = ref<string[]>([]);
const isDeletingDecks = ref(false);

const filteredDecks = computed(() => {
  const query = historyQuery.value.trim().toLowerCase();

  if (!query) {
    return recentDecks.value;
  }

  return recentDecks.value.filter((deck) =>
    [deck.title, deck.subject, deck.focus, deck.status, deck.updatedAt]
      .some((value) => value.toLowerCase().includes(query)),
  );
});

const railDecks = computed(() => filteredDecks.value.slice(0, 8));
const selectedForDeletionCount = computed(() => deletionSelection.value.length);

const workspaceSummary = computed(() => {
  if (!hasStartedConversation.value) {
    return '新的教学对话已就绪，可以继续从历史课件接着做，也可以直接开始生成。';
  }

  return `已完成 ${conversationCount.value} 轮对话，当前聚焦于 ${lessonBrief.value.subject} 的 ${lessonBrief.value.title}。`;
});

function getDeckMonogram(title: string) {
  const normalized = title.replace(/\s+/g, '').trim();

  return normalized.slice(0, 2) || '课件';
}

async function openSidebarSearch() {
  if (isSidebarCollapsed.value) {
    studio.toggleSidebarCollapsed();
  }

  await nextTick();
  searchInput.value?.focus();
}

function isDeckMarkedForDeletion(deckId: string) {
  return deletionSelection.value.includes(deckId);
}

function toggleDeletionSelection(deckId: string) {
  deletionSelection.value = isDeckMarkedForDeletion(deckId)
    ? deletionSelection.value.filter((id) => id !== deckId)
    : [...deletionSelection.value, deckId];
}

function clearDeletionSelection() {
  deletionSelection.value = [];
}

async function deleteMarkedDecks() {
  if (!deletionSelection.value.length || isDeletingDecks.value) {
    return;
  }

  isDeletingDecks.value = true;
  const deleted = await studio.deleteDecks(deletionSelection.value);
  isDeletingDecks.value = false;

  if (deleted) {
    clearDeletionSelection();
  }
}
</script>

<style scoped>
.sidebar-shell-enter-active,
.sidebar-shell-leave-active {
  transition:
    opacity 260ms ease,
    transform 460ms cubic-bezier(0.22, 1, 0.36, 1),
    filter 460ms ease;
}

.sidebar-shell-enter-from,
.sidebar-shell-leave-to {
  opacity: 0;
  filter: blur(8px);
}

.sidebar-shell-enter-from {
  transform: translateX(-14px) scale(0.985);
}

.sidebar-shell-leave-to {
  transform: translateX(10px) scale(0.985);
}

.sidebar-history-scroll {
  scrollbar-gutter: stable;
  scrollbar-width: thin;
  scrollbar-color: rgb(15 23 42 / 24%) transparent;
}

.sidebar-history-scroll::-webkit-scrollbar {
  width: 8px;
}

.sidebar-history-scroll::-webkit-scrollbar-track {
  background: transparent;
}

.sidebar-history-scroll::-webkit-scrollbar-thumb {
  background: rgb(15 23 42 / 16%);
  border: 2px solid transparent;
  border-radius: 999px;
  background-clip: content-box;
}

.sidebar-history-scroll:hover::-webkit-scrollbar-thumb {
  background: rgb(15 23 42 / 28%);
  background-clip: content-box;
}

.sidebar-template-description {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
</style>
