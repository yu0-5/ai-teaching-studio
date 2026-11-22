<template>
  <div ref="root" class="profile-select">
    <button
      ref="trigger"
      class="select-trigger"
      :class="{ 'select-trigger-open': isOpen, 'select-trigger-placeholder': !hasValue }"
      type="button"
      :aria-expanded="isOpen"
      aria-haspopup="listbox"
      @click="toggleOpen"
      @keydown.down.prevent="openMenu"
      @keydown.enter.prevent="toggleOpen"
      @keydown.space.prevent="toggleOpen"
    >
      <span class="select-copy">
        <span class="select-value">{{ displayLabel }}</span>
        <span v-if="displayHint" class="select-meta">{{ displayHint }}</span>
      </span>

      <svg class="select-icon" viewBox="0 0 20 20" fill="none" aria-hidden="true">
        <path d="M5 7.5L10 12.5L15 7.5" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="1.9" />
      </svg>
    </button>

    <Teleport to="body">
      <transition name="select-pop">
        <div
          v-if="isOpen"
          ref="menu"
          class="select-menu"
          :style="menuStyle"
          role="listbox"
          :aria-label="ariaLabel"
        >
          <div v-if="searchable" class="select-search-shell">
            <input
              ref="searchInput"
              v-model.trim="query"
              class="select-search-input"
              type="text"
              :placeholder="searchPlaceholder"
              @keydown.enter.prevent="selectFromSearch"
              @keydown.esc.stop.prevent="closeMenu"
            />
          </div>

          <div class="select-options">
            <button
              v-for="option in filteredOptions"
              :key="option.value"
              class="select-option"
              :class="{ 'select-option-active': option.value === modelValue }"
              type="button"
              role="option"
              :aria-selected="option.value === modelValue"
              @click="selectOption(option.value)"
            >
              <span class="select-option-mark" />
              <span class="select-option-copy">
                <span class="select-option-label">{{ option.label }}</span>
                <span v-if="option.hint" class="select-option-hint">{{ option.hint }}</span>
              </span>
            </button>

            <button
              v-if="showCustomOption"
              class="select-option select-option-create"
              type="button"
              @click="selectOption(trimmedQuery)"
            >
              <span class="select-option-mark select-option-mark-create" />
              <span class="select-option-copy">
                <span class="select-option-label">使用“{{ trimmedQuery }}”</span>
                <span class="select-option-hint">作为新的自定义选项保存</span>
              </span>
            </button>

            <div v-if="filteredOptions.length === 0 && !showCustomOption" class="select-empty">
              {{ emptyText }}
            </div>
          </div>
        </div>
      </transition>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue';

type SelectOption = string | { label: string; value: string; hint?: string };
type NormalizedOption = { label: string; value: string; hint?: string };

const props = withDefaults(
  defineProps<{
    modelValue: string;
    options: SelectOption[];
    placeholder?: string;
    ariaLabel?: string;
    searchable?: boolean;
    allowCustom?: boolean;
    searchPlaceholder?: string;
    emptyText?: string;
  }>(),
  {
    placeholder: '请选择',
    ariaLabel: '选项列表',
    searchable: false,
    allowCustom: false,
    searchPlaceholder: '搜索选项',
    emptyText: '没有找到匹配项',
  },
);

const emit = defineEmits<{
  'update:modelValue': [value: string];
}>();

const root = ref<HTMLElement | null>(null);
const trigger = ref<HTMLButtonElement | null>(null);
const menu = ref<HTMLElement | null>(null);
const searchInput = ref<HTMLInputElement | null>(null);
const isOpen = ref(false);
const query = ref('');
const menuStyle = ref<Record<string, string>>({});

const normalizedOptions = computed<NormalizedOption[]>(() =>
  props.options.map((option) =>
    typeof option === 'string'
      ? {
          label: option,
          value: option,
        }
      : option,
  ),
);

const selectedOption = computed(() =>
  normalizedOptions.value.find((option) => option.value === props.modelValue),
);

const trimmedQuery = computed(() => query.value.trim());

const filteredOptions = computed(() => {
  if (!props.searchable || trimmedQuery.value.length === 0) {
    return normalizedOptions.value;
  }

  const keyword = trimmedQuery.value.toLowerCase();
  return normalizedOptions.value.filter((option) => {
    const haystacks = [option.label, option.value, option.hint ?? ''];
    return haystacks.some((value) => value.toLowerCase().includes(keyword));
  });
});

const showCustomOption = computed(() => {
  if (!props.searchable || !props.allowCustom || trimmedQuery.value.length === 0) {
    return false;
  }

  return !normalizedOptions.value.some((option) => option.label === trimmedQuery.value || option.value === trimmedQuery.value);
});

const hasValue = computed(() => props.modelValue.trim().length > 0);
const displayLabel = computed(() => selectedOption.value?.label ?? (props.modelValue || props.placeholder));
const displayHint = computed(() => selectedOption.value?.hint ?? '');

function updateMenuPosition() {
  if (!isOpen.value || !trigger.value) {
    return;
  }

  const rect = trigger.value.getBoundingClientRect();
  const viewportPadding = 16;
  const gap = 12;
  const width = Math.min(rect.width, window.innerWidth - viewportPadding * 2);
  const left = Math.min(Math.max(viewportPadding, rect.left), window.innerWidth - viewportPadding - width);
  const spaceBelow = window.innerHeight - rect.bottom - viewportPadding;
  const spaceAbove = rect.top - viewportPadding;
  const prefersAbove = spaceBelow < 260 && spaceAbove > spaceBelow;
  const availableHeight = Math.max(180, Math.min(360, (prefersAbove ? spaceAbove : spaceBelow) - gap));
  const top = prefersAbove
    ? Math.max(viewportPadding, rect.top - availableHeight - gap)
    : Math.min(window.innerHeight - viewportPadding - availableHeight, rect.bottom + gap);

  menuStyle.value = {
    position: 'fixed',
    top: `${top}px`,
    left: `${left}px`,
    width: `${width}px`,
    maxHeight: `${availableHeight}px`,
    zIndex: '240',
  };
}

async function openMenu() {
  isOpen.value = true;
  query.value = '';
  await nextTick();
  updateMenuPosition();

  if (props.searchable) {
    searchInput.value?.focus();
  }
}

function closeMenu() {
  isOpen.value = false;
  query.value = '';
}

function toggleOpen() {
  if (isOpen.value) {
    closeMenu();
    return;
  }

  void openMenu();
}

function selectOption(value: string) {
  emit('update:modelValue', value);
  closeMenu();
}

function selectFromSearch() {
  if (filteredOptions.value.length > 0) {
    selectOption(filteredOptions.value[0].value);
    return;
  }

  if (showCustomOption.value) {
    selectOption(trimmedQuery.value);
  }
}

function handlePointerDown(event: PointerEvent) {
  const target = event.target;
  if (!(target instanceof Node)) {
    return;
  }

  if (root.value?.contains(target) || menu.value?.contains(target)) {
    return;
  }

  closeMenu();
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape') {
    closeMenu();
  }
}

function handleViewportChange() {
  updateMenuPosition();
}

watch(
  () => props.modelValue,
  () => {
    if (isOpen.value) {
      updateMenuPosition();
    }
  },
);

watch(isOpen, async (open) => {
  if (!open) {
    return;
  }

  await nextTick();
  updateMenuPosition();
});

onMounted(() => {
  document.addEventListener('pointerdown', handlePointerDown);
  document.addEventListener('keydown', handleKeydown);
  window.addEventListener('resize', handleViewportChange);
  window.addEventListener('scroll', handleViewportChange, true);
});

onBeforeUnmount(() => {
  document.removeEventListener('pointerdown', handlePointerDown);
  document.removeEventListener('keydown', handleKeydown);
  window.removeEventListener('resize', handleViewportChange);
  window.removeEventListener('scroll', handleViewportChange, true);
});
</script>

<style scoped>
.profile-select {
  position: relative;
}

.select-trigger {
  display: flex;
  min-height: 2.8rem;
  width: 100%;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  border: 1px solid rgba(20, 20, 20, 0.12);
  border-radius: 18px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.94), rgba(247, 244, 238, 0.88)),
    rgba(255, 255, 255, 0.84);
  padding: 0.72rem 0.95rem;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.84);
  text-align: left;
  transition: border-color 180ms ease, box-shadow 180ms ease, transform 180ms ease;
}

.select-trigger:hover {
  border-color: rgba(20, 20, 20, 0.24);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.88),
    0 12px 24px rgba(20, 20, 20, 0.04);
}

.select-trigger:focus-visible,
.select-trigger-open {
  border-color: rgba(29, 46, 69, 0.48);
  box-shadow:
    0 0 0 5px rgba(29, 46, 69, 0.12),
    0 14px 28px rgba(29, 46, 69, 0.08);
  outline: 0;
  transform: translateY(-1px);
}

.select-trigger-placeholder .select-value {
  color: rgba(20, 20, 20, 0.38);
}

.select-copy {
  display: flex;
  min-width: 0;
  flex-direction: column;
}

.select-value {
  overflow: hidden;
  color: rgba(20, 20, 20, 0.88);
  font-size: 0.98rem;
  line-height: 1.45;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.select-meta {
  margin-top: 0.22rem;
  color: rgba(20, 20, 20, 0.46);
  font-size: 0.73rem;
  line-height: 1.5;
}

.select-icon {
  height: 1.18rem;
  width: 1.18rem;
  flex: none;
  color: rgba(20, 20, 20, 0.72);
  transition: transform 180ms ease, color 180ms ease;
}

.select-trigger-open .select-icon {
  color: rgba(20, 20, 20, 0.9);
  transform: rotate(180deg);
}

.select-menu {
  overflow: auto;
  border: 1px solid rgba(20, 20, 20, 0.1);
  border-radius: 22px;
  background:
    radial-gradient(circle at top left, rgba(255, 255, 255, 0.9), transparent 52%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.97), rgba(245, 242, 236, 0.97));
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.84),
    0 28px 52px rgba(20, 20, 20, 0.18);
  backdrop-filter: blur(18px);
}

.select-search-shell {
  position: sticky;
  top: 0;
  z-index: 1;
  border-bottom: 1px solid rgba(20, 20, 20, 0.08);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(245, 242, 236, 0.94)),
    rgba(255, 255, 255, 0.94);
  padding: 0.85rem 0.9rem 0.7rem;
}

.select-search-input {
  width: 100%;
  min-height: 2.75rem;
  border: 1px solid rgba(20, 20, 20, 0.12);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.9);
  padding: 0.7rem 0.9rem;
  color: rgba(20, 20, 20, 0.88);
  font-size: 0.92rem;
  outline: 0;
  transition: border-color 180ms ease, box-shadow 180ms ease;
}

.select-search-input:focus {
  border-color: rgba(29, 46, 69, 0.42);
  box-shadow: 0 0 0 4px rgba(29, 46, 69, 0.08);
}

.select-search-input::placeholder {
  color: rgba(20, 20, 20, 0.36);
}

.select-options {
  overflow: visible;
}

.select-option {
  display: flex;
  width: 100%;
  align-items: flex-start;
  gap: 0.8rem;
  border: 0;
  border-top: 1px solid rgba(20, 20, 20, 0.06);
  background: transparent;
  padding: 0.95rem 1rem;
  text-align: left;
  transition: background-color 160ms ease, color 160ms ease;
}

.select-option:first-child {
  border-top: 0;
}

.select-option:hover,
.select-option:focus-visible {
  background: rgba(29, 46, 69, 0.08);
  outline: 0;
}

.select-option-active {
  background: linear-gradient(90deg, rgba(29, 46, 69, 0.12), rgba(29, 46, 69, 0.05));
}

.select-option-create {
  background: rgba(29, 46, 69, 0.04);
}

.select-option-mark {
  margin-top: 0.38rem;
  height: 0.48rem;
  width: 0.48rem;
  flex: none;
  border-radius: 999px;
  background: rgba(20, 20, 20, 0.14);
  box-shadow: inset 0 0 0 1px rgba(20, 20, 20, 0.04);
}

.select-option-mark-create {
  background: rgba(29, 46, 69, 0.38);
}

.select-option-active .select-option-mark {
  background: #1d2e45;
  box-shadow: 0 0 0 5px rgba(29, 46, 69, 0.08);
}

.select-option-copy {
  display: flex;
  min-width: 0;
  flex: 1;
  flex-direction: column;
}

.select-option-label {
  color: rgba(20, 20, 20, 0.84);
  font-size: 0.96rem;
  line-height: 1.5;
}

.select-option-hint {
  margin-top: 0.18rem;
  color: rgba(20, 20, 20, 0.48);
  font-size: 0.74rem;
  line-height: 1.5;
}

.select-empty {
  padding: 1rem;
  color: rgba(20, 20, 20, 0.46);
  font-size: 0.88rem;
  text-align: center;
}

.select-pop-enter-active,
.select-pop-leave-active {
  transition: opacity 160ms ease, transform 160ms ease;
}

.select-pop-enter-from,
.select-pop-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}
</style>
