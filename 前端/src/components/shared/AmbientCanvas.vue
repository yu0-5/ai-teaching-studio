<template>
  <div class="pointer-events-none absolute inset-0 overflow-hidden">
    <div class="absolute inset-0 opacity-[0.035] dot-grid" />
    <div
      class="absolute left-1/2 top-[-180px] h-[420px] w-[780px] -translate-x-1/2 rounded-full bg-white/80 blur-3xl"
    />
    <div
      class="absolute left-[6%] top-[16%] h-[320px] w-[320px] rounded-full blur-3xl"
      :class="variant === 'studio' ? 'bg-black/[0.04]' : 'bg-black/[0.03]'"
    />
    <div
      class="absolute bottom-[8%] right-[8%] h-[280px] w-[280px] rounded-full blur-3xl"
      :class="variant === 'studio' ? 'bg-black/[0.035]' : 'bg-black/[0.025]'"
    />
    <div
      class="absolute bottom-[24%] left-[34%] h-[220px] w-[220px] rounded-full bg-white/45 blur-3xl"
      :class="variant === 'studio' ? 'opacity-90' : 'opacity-70'"
    />
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    variant?: 'warm' | 'studio';
  }>(),
  {
    variant: 'warm',
  },
);
</script>
