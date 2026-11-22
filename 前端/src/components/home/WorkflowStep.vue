<template>
  <div class="relative rounded-[28px] border border-black/10 bg-white/75 p-6 shadow-[0_14px_40px_rgba(0,0,0,0.05)]">
    <div class="flex items-center gap-3">
      <div class="flex h-10 w-10 items-center justify-center rounded-full bg-black text-sm font-semibold text-white">
        {{ step }}
      </div>
      <div class="text-[11px] uppercase tracking-[0.22em] text-black/40">
        {{ eyebrow }}
      </div>
    </div>
    <h3 class="mt-6 text-lg font-semibold text-black/90">
      {{ title }}
    </h3>
    <p class="mt-3 text-sm leading-7 text-black/60">
      {{ body }}
    </p>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  step: string;
  eyebrow: string;
  title: string;
  body: string;
}>();
</script>
