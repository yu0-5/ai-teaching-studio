<template>
  <article
    class="soft-panel fade-rise rounded-[28px] p-6 md:p-7"
    :style="{ animationDelay }"
  >
    <div class="flex items-center gap-3">
      <div
        class="flex h-11 w-11 items-center justify-center rounded-2xl text-sm font-semibold"
        :style="{ background: accentBackground, color: accent }"
      >
        {{ icon }}
      </div>
      <div class="text-[11px] uppercase tracking-[0.24em] text-black/40">
        {{ eyebrow }}
      </div>
    </div>
    <h3 class="mt-6 text-xl font-semibold text-black/90">
      {{ title }}
    </h3>
    <p class="mt-3 text-sm leading-7 text-black/60">
      {{ body }}
    </p>
  </article>
</template>

<script setup lang="ts">
import { computed } from 'vue';

const props = withDefaults(
  defineProps<{
    eyebrow: string;
    title: string;
    body: string;
    icon: string;
    accent?: string;
    animationDelay?: string;
  }>(),
  {
    accent: '#141414',
    animationDelay: '0s',
  },
);

const accentBackground = computed(() => `${props.accent}14`);
</script>
