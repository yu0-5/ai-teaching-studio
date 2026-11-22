<template>
  <svg
    :width="size"
    :height="size"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    :stroke-width="strokeWidth"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
  >
    <template v-if="name === 'sidebar-left'">
      <rect x="3.5" y="4.5" width="17" height="15" rx="3" />
      <path d="M9 4.5v15" />
      <path d="M7.5 9.25 5.25 12l2.25 2.75" />
    </template>

    <template v-else-if="name === 'sidebar-right'">
      <rect x="3.5" y="4.5" width="17" height="15" rx="3" />
      <path d="M15 4.5v15" />
      <path d="m16.5 9.25 2.25 2.75-2.25 2.75" />
    </template>

    <template v-else-if="name === 'edit'">
      <path d="M12 20h9" />
      <path d="M16.5 3.5a2.12 2.12 0 1 1 3 3L7 19l-4 1 1-4Z" />
    </template>

    <template v-else-if="name === 'search'">
      <circle cx="11" cy="11" r="6.5" />
      <path d="m20 20-3.5-3.5" />
    </template>

    <template v-else-if="name === 'grid'">
      <rect x="4" y="4" width="6.5" height="6.5" rx="1.5" />
      <rect x="13.5" y="4" width="6.5" height="6.5" rx="1.5" />
      <rect x="4" y="13.5" width="6.5" height="6.5" rx="1.5" />
      <rect x="13.5" y="13.5" width="6.5" height="6.5" rx="1.5" />
    </template>

    <template v-else-if="name === 'user'">
      <circle cx="12" cy="8.5" r="3.25" />
      <path d="M5.5 19a6.5 6.5 0 0 1 13 0" />
    </template>

    <template v-else-if="name === 'file'">
      <path d="M8 3.5h6l4 4V20a1.5 1.5 0 0 1-1.5 1.5h-8A1.5 1.5 0 0 1 7 20V5a1.5 1.5 0 0 1 1-1.41Z" />
      <path d="M14 3.5V8h4.5" />
    </template>

    <template v-else-if="name === 'image'">
      <rect x="3.5" y="5" width="17" height="14" rx="2.5" />
      <circle cx="9" cy="10" r="1.5" />
      <path d="m6.5 17 4.25-4.25L13.5 15.5l2-2 2 3.5" />
    </template>

    <template v-else-if="name === 'outline'">
      <circle cx="6" cy="7" r="1" fill="currentColor" stroke="none" />
      <circle cx="6" cy="12" r="1" fill="currentColor" stroke="none" />
      <circle cx="6" cy="17" r="1" fill="currentColor" stroke="none" />
      <path d="M10 7h8" />
      <path d="M10 12h8" />
      <path d="M10 17h8" />
    </template>

    <template v-else-if="name === 'layers'">
      <path d="m12 4 8 4-8 4-8-4 8-4Z" />
      <path d="m4 12 8 4 8-4" />
      <path d="m4 16 8 4 8-4" />
    </template>

    <template v-else-if="name === 'wand'">
      <path d="m6 20 8.5-8.5" />
      <path d="m13.5 5.5 1-2.5 1 2.5 2.5 1-2.5 1-1 2.5-1-2.5-2.5-1 2.5-1Z" />
      <path d="m18 13 0.75-1.75L19.5 13l1.75 0.75L19.5 14.5 18.75 16 18 14.5l-1.5-0.75L18 13Z" />
      <path d="M5 19 3.5 20.5" />
    </template>

    <template v-else-if="name === 'clock'">
      <circle cx="12" cy="12" r="8" />
      <path d="M12 8v4.5l3 1.75" />
    </template>

    <template v-else-if="name === 'sparkles'">
      <path d="m12 3 1.1 3.2L16.5 7l-3.4 0.8L12 11l-1.1-3.2L7.5 7l3.4-0.8L12 3Z" />
      <path d="m18 12 0.7 2 2 0.7-2 0.7-0.7 2-0.7-2-2-0.7 2-0.7 0.7-2Z" />
      <path d="m6 13 0.8 2.2L9 16l-2.2 0.8L6 19l-0.8-2.2L3 16l2.2-0.8L6 13Z" />
    </template>

    <template v-else-if="name === 'eye'">
      <path d="M2.5 12s3.5-6 9.5-6 9.5 6 9.5 6-3.5 6-9.5 6-9.5-6-9.5-6Z" />
      <circle cx="12" cy="12" r="2.75" />
    </template>

    <template v-else-if="name === 'download'">
      <path d="M12 4.5v10" />
      <path d="m8.5 11.5 3.5 3.5 3.5-3.5" />
      <path d="M5 19.5h14" />
    </template>

    <template v-else-if="name === 'mic'">
      <path d="M12 4.5a2.75 2.75 0 0 1 2.75 2.75v4.5a2.75 2.75 0 1 1-5.5 0v-4.5A2.75 2.75 0 0 1 12 4.5Z" />
      <path d="M6.5 11.25a5.5 5.5 0 0 0 11 0" />
      <path d="M12 16.75v3" />
      <path d="M9 20h6" />
    </template>

    <template v-else-if="name === 'chevron-right'">
      <path d="m9 6 6 6-6 6" />
    </template>
  </svg>
</template>

<script setup lang="ts">
type AppIconName =
  | 'sidebar-left'
  | 'sidebar-right'
  | 'edit'
  | 'search'
  | 'grid'
  | 'user'
  | 'file'
  | 'image'
  | 'outline'
  | 'layers'
  | 'wand'
  | 'clock'
  | 'sparkles'
  | 'eye'
  | 'download'
  | 'mic'
  | 'chevron-right';

withDefaults(defineProps<{
  name: AppIconName;
  size?: number;
  strokeWidth?: number;
}>(), {
  size: 20,
  strokeWidth: 1.8,
});
</script>
