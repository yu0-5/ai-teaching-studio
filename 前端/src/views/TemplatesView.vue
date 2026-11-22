<template>
  <div class="relative h-screen overflow-hidden bg-[#ece9e1]">
    <AmbientCanvas />

    <div class="relative mx-auto flex h-full max-w-[1460px] flex-col overflow-hidden px-4 py-5 md:px-6">
      <header class="glass-panel flex items-center justify-between rounded-[28px] px-5 py-4 md:px-6">
        <AppMark />
        <div class="flex items-center gap-2">
          <RouterLink class="capsule-button" to="/">
            返回首页
          </RouterLink>
          <RouterLink class="primary-button" to="/studio">
            打开工作台
          </RouterLink>
        </div>
      </header>

      <div class="min-h-0 flex-1 overflow-y-auto pt-6">
        <section class="pb-10 pt-4 md:pt-10">
          <div class="section-chip">
            模板中心
          </div>
          <h1 class="mt-6 max-w-[820px] text-4xl font-semibold leading-[1.06] text-black/90 md:text-6xl">
            为不同课堂情境准备的
            <br class="hidden md:block" />
            课件视觉方向。
          </h1>
          <p class="mt-6 max-w-[620px] text-base leading-8 text-black/60 md:text-lg">
            模板中心不是单纯的封面样式库，而是把“公开课、探究课、培训课、复习课”的表达重点做成可切换的界面系统。
          </p>
        </section>

        <section class="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
          <TemplateShowcase
            v-for="template in templates"
            :key="template.id"
            :template="template"
          />
        </section>

        <section class="grid gap-4 pt-16 lg:grid-cols-3">
          <article
            v-for="group in groupedTemplates"
            :key="group.category"
            class="soft-panel rounded-[28px] p-6"
          >
            <div class="text-[11px] uppercase tracking-[0.24em] text-black/40">
              {{ group.category }}
            </div>
            <h2 class="mt-4 text-2xl font-semibold text-black/90">
              {{ group.headline }}
            </h2>
            <p class="mt-4 text-sm leading-7 text-black/60">
              {{ group.description }}
            </p>
            <div class="mt-6 space-y-3">
              <div
                v-for="template in group.items"
                :key="template.id"
                class="rounded-[22px] border border-black/10 bg-white/80 p-4"
              >
                <div class="text-sm font-medium text-black/80">
                  {{ template.name }}
                </div>
                <div class="mt-2 text-sm leading-6 text-black/50">
                  {{ template.description }}
                </div>
              </div>
            </div>
          </article>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { storeToRefs } from 'pinia';
import { RouterLink } from 'vue-router';

import TemplateShowcase from '@/components/home/TemplateShowcase.vue';
import AmbientCanvas from '@/components/shared/AmbientCanvas.vue';
import AppMark from '@/components/shared/AppMark.vue';
import { useStudioStore } from '@/stores/studio';

const studio = useStudioStore();
const { templates } = storeToRefs(studio);

const groupedTemplates = computed(() => [
  {
    category: '公开课',
    headline: '更克制，也更有评审感',
    description: '强调标题层级、图文留白和关键公式高对比，适合需要展示专业度的授课场景。',
    items: templates.value.filter((template) => template.category === '公开课'),
  },
  {
    category: '探究课',
    headline: '把探索过程做得更清晰',
    description: '适合实验、演示、观察和问题驱动式课堂，让步骤、结论和互动节点更容易组织。',
    items: templates.value.filter((template) => template.category === '探究课'),
  },
  {
    category: '培训与复习',
    headline: '信息密度更高，但依旧轻盈',
    description: '服务教师培训、说课、研修分享和复习梳理，强调结构化内容、卡片式总结和低压力阅读体验。',
    items: templates.value.filter((template) => ['培训课', '复习课'].includes(template.category)),
  },
]);
</script>
