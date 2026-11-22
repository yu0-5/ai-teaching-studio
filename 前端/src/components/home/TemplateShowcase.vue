<template>
  <article class="soft-panel rounded-[28px] p-4 md:p-5">
    <div
      class="surface-border relative h-48 overflow-hidden rounded-[24px] p-5"
      :style="{ background: template.preview }"
    >
      <div class="absolute inset-0 bg-[linear-gradient(135deg,rgba(255,255,255,0.34),transparent)]" />
      <div class="relative flex h-full flex-col justify-between">
        <div class="flex items-center justify-between">
          <div class="rounded-full border border-black/10 bg-white/80 px-3 py-1 text-[10px] uppercase tracking-[0.18em] text-black/40">
            {{ template.category }}
          </div>
          <div class="rounded-full bg-black/90 px-3 py-1 text-[10px] uppercase tracking-[0.18em] text-white/80">
          可用于生成
          </div>
        </div>
        <div>
          <div class="text-lg font-semibold text-black/90">
            {{ template.name }}
          </div>
          <div class="mt-2 max-w-[240px] text-sm leading-6 text-black/60">
            {{ template.description }}
          </div>
        </div>
      </div>
    </div>
    <div class="mt-4 flex flex-wrap gap-2">
      <span
        v-for="tag in template.tags"
        :key="tag"
        class="rounded-full border border-black/10 bg-white/75 px-3 py-1 text-xs text-black/50"
      >
        {{ tag }}
      </span>
    </div>
  </article>
</template>

<script setup lang="ts">
import type { TemplateTheme } from '@/types/studio';

defineProps<{
  template: TemplateTheme;
}>();
</script>
