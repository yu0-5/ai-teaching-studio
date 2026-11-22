<template>
  <div class="relative min-h-screen overflow-x-hidden bg-[#ece9e1]">
    <AmbientCanvas />

    <div class="pointer-events-none absolute inset-0 bg-[radial-gradient(circle_at_top_right,rgba(255,255,255,0.6),transparent_30%),radial-gradient(circle_at_14%_18%,rgba(37,58,85,0.08),transparent_24%)]" />

    <div class="relative mx-auto flex min-h-screen w-full max-w-[1760px] flex-col px-4 py-5 md:px-6 xl:px-8 2xl:px-10">
      <header class="glass-panel top-header rounded-[28px] px-5 py-4 md:px-6">
        <div class="flex flex-col gap-4 xl:flex-row xl:items-center xl:justify-between">
          <div class="flex items-start gap-4">
            <div class="brand-mark rounded-[22px] px-3 py-3">
              <AppMark />
            </div>

            <div>
              <div class="text-[11px] uppercase tracking-[0.28em] text-black/38">
                智能课件工作台
              </div>
              <div class="mt-2 flex flex-wrap items-center gap-2 text-sm text-black/44">
                <RouterLink class="breadcrumb-link" to="/">
                  首页
                </RouterLink>
                <span>/</span>
                <span>个人信息</span>
                <span>/</span>
                <span class="font-medium text-black/72">编辑资料</span>
              </div>
              <div class="mt-3">
                <span class="header-status">
                  智能档案已同步至工作台
                </span>
              </div>
            </div>
          </div>

          <nav class="flex flex-wrap items-center gap-2">
            <RouterLink class="top-nav-link" to="/templates">
              模板中心
            </RouterLink>
            <RouterLink class="top-nav-link" to="/studio">
              课件工作台
            </RouterLink>
            <RouterLink aria-current="page" class="top-nav-link top-nav-link-active" to="/profile">
              个人信息
            </RouterLink>
          </nav>
        </div>
      </header>

      <main class="flex-1 pb-8 pt-6">
        <section class="grid gap-5 xl:grid-cols-[300px_minmax(0,1fr)] 2xl:grid-cols-[340px_minmax(0,1fr)]">
          <aside class="space-y-4 lg:sticky lg:top-6 lg:self-start">
            <article class="soft-panel profile-identity-card rounded-[30px] p-5 md:p-6">
              <div class="flex items-start justify-between gap-4">
                <div class="profile-avatar">
                  <img src="/avatar-liu-haoyang.jpg" alt="刘昊洋头像" />
                </div>

                <div class="completion-pill completion-pill-compact">
                  <span>完整度</span>
                  <strong>{{ profileCompletion }}%</strong>
                </div>
              </div>

              <div class="mt-5">
                <div class="profile-kicker profile-kicker-soft">
                  教师资料
                </div>
                <h1 class="mt-3 text-[1.9rem] font-semibold tracking-[-0.04em] text-black/90">
                  {{ profileForm.name }}
                </h1>
                <p class="mt-2 text-sm font-medium text-black/62">
                  {{ profileForm.role }}
                </p>
                <p class="mt-2 text-sm text-black/48">
                  {{ profileForm.school }}
                </p>
              </div>

              <div class="profile-chip-row mt-5">
                <span class="profile-chip">{{ profileForm.subject }}</span>
                <span class="profile-chip">{{ profileForm.gradeBand }}</span>
                <span class="profile-chip">{{ selectedTemplateLabel }}</span>
              </div>
            </article>

            <article class="soft-panel sidebar-module rounded-[24px] p-4">
              <div class="sidebar-heading">
                <span>当前模块</span>
                <span>{{ sectionLinks.length }} 项</span>
              </div>

              <div class="mt-4 space-y-2">
                <button
                  v-for="section in sectionLinks"
                  :key="section.id"
                  class="anchor-link"
                  :class="{ 'anchor-link-active': activeSectionId === section.id }"
                  type="button"
                  @click="scrollToSection(section.id)"
                >
                  <span class="anchor-link-marker" />
                  <span class="anchor-link-copy">
                    <span class="anchor-link-label">{{ section.label }}</span>
                    <span class="anchor-link-note">{{ section.description }}</span>
                  </span>
                  <span class="anchor-link-state">
                    {{ activeSectionId === section.id ? '当前' : '跳转' }}
                  </span>
                </button>
              </div>
            </article>

            <article class="soft-panel sidebar-module rounded-[24px] p-4">
              <div class="sidebar-heading">
                <span>智能画像摘要</span>
                <span>{{ profileCompletion }}%</span>
              </div>

              <div class="mt-4">
                <div class="flex items-center justify-between text-sm text-black/56">
                  <span>资料完成度</span>
                  <span>{{ profileCompletion }}%</span>
                </div>
                <div class="mt-3 h-2 rounded-full bg-black/8">
                  <div
                    class="h-full rounded-full bg-[linear-gradient(90deg,#1e2f46_0%,#56677d_100%)] transition-all duration-500"
                    :style="{ width: `${profileCompletion}%` }"
                  />
                </div>
              </div>

              <div class="snapshot-grid mt-4">
                <div class="snapshot-metric">
                  <span>学科</span>
                  <strong>{{ profileForm.subject }}</strong>
                </div>
                <div class="snapshot-metric">
                  <span>学段</span>
                  <strong>{{ profileForm.gradeBand }}</strong>
                </div>
                <div class="snapshot-metric">
                  <span>教学风格</span>
                  <strong>{{ teachingStyleLabel }}</strong>
                </div>
                <div class="snapshot-metric">
                  <span>输出偏好</span>
                  <strong>{{ outputPreferenceLabel }}</strong>
                </div>
              </div>

              <div class="snapshot-summary mt-4">
                <div class="snapshot-summary-label">
                  智能理解摘要
                </div>
                <p class="mt-2 text-sm leading-6 text-black/52">
                  {{ aiUnderstandingSummary }}
                </p>
              </div>
            </article>
          </aside>

          <article class="glass-panel editor-shell rounded-[30px] p-6 md:p-8">
            <div class="editor-hero flex flex-col gap-4 xl:flex-row xl:items-start xl:justify-between">
              <div class="max-w-[680px]">
                <div class="section-chip">
                  账号资料
                </div>
                <h2 class="mt-4 text-3xl font-semibold tracking-[-0.03em] text-black/90">
                  编辑资料
                </h2>
                <p class="mt-3 text-base leading-8 text-black/60">
                  完善资料后，系统将更精准地生成符合您教学风格的课件与教案。您填写的学段、学科和教学偏好会影响生成内容的风格与难度。
                </p>
              </div>

              <div class="impact-card rounded-[24px] p-4">
                <div class="text-[11px] uppercase tracking-[0.24em] text-black/34">
                  智能生成偏好
                </div>
                <div class="mt-4 space-y-3">
                  <div class="summary-row">
                    <span>学科</span>
                    <strong>{{ profileForm.subject }}</strong>
                  </div>
                  <div class="summary-row">
                    <span>学段</span>
                    <strong>{{ profileForm.gradeBand }}</strong>
                  </div>
                  <div class="summary-row">
                    <span>共创</span>
                    <strong>{{ profileForm.collaborationStyle }}</strong>
                  </div>
                </div>
              </div>
            </div>

            <form class="mt-8 space-y-6" @submit.prevent="saveProfile">
              <section id="basic-profile" class="editor-section" data-profile-section>
                <div class="section-band">
                  <div class="section-icon">
                    <svg viewBox="0 0 20 20" fill="none" aria-hidden="true">
                      <path d="M10 10.2a3.1 3.1 0 1 0 0-6.2 3.1 3.1 0 0 0 0 6.2Z" stroke="currentColor" stroke-width="1.6" />
                      <path d="M4.4 16.2a5.9 5.9 0 0 1 11.2 0" stroke="currentColor" stroke-linecap="round" stroke-width="1.6" />
                    </svg>
                  </div>
                  <div>
                    <div class="section-eyebrow">
                      基础信息
                    </div>
                    <h3 class="section-heading">
                      基础资料
                    </h3>
                  </div>
                </div>
                <p class="section-copy">
                  用于身份识别、通知投递和主页展示，保持简洁但足够完整。
                </p>

                <div class="mt-5 grid gap-4 md:grid-cols-2">
                  <label class="info-field">
                    <span class="info-label">姓名</span>
                    <input v-model.trim="profileForm.name" class="info-input" type="text" placeholder="请输入姓名" />
                  </label>

                  <label class="info-field">
                    <span class="info-label">角色</span>
                    <input v-model.trim="profileForm.role" class="info-input" type="text" placeholder="例如：数学教师 / 备课组长" />
                  </label>

                  <label class="info-field">
                    <span class="info-label">学校 / 机构</span>
                    <input v-model.trim="profileForm.school" class="info-input" type="text" placeholder="请输入学校名称" />
                  </label>

                  <label class="info-field">
                    <span class="info-label">所在城市</span>
                    <input v-model.trim="profileForm.city" class="info-input" type="text" placeholder="请输入城市" />
                  </label>

                  <label class="info-field">
                    <span class="info-label">学校邮箱</span>
                    <input v-model.trim="profileForm.email" class="info-input" type="email" placeholder="请输入学校邮箱" />
                  </label>

                  <label class="info-field">
                    <span class="info-label">联系电话</span>
                    <input v-model.trim="profileForm.phone" class="info-input" type="tel" placeholder="请输入联系电话" />
                  </label>
                </div>

                <label class="info-field mt-4 block">
                  <span class="info-label">个人简介</span>
                  <textarea
                    v-model.trim="profileForm.bio"
                    class="info-input min-h-[120px] resize-y"
                    rows="4"
                    placeholder="简单介绍你的授课风格或教研方向"
                  />
                </label>
              </section>

              <section id="teaching-preferences" class="editor-section" data-profile-section>
                <div class="section-band">
                  <div class="section-icon section-icon-alt">
                    <svg viewBox="0 0 20 20" fill="none" aria-hidden="true">
                      <path d="M5.2 7.2 10 4l4.8 3.2v5.6L10 16l-4.8-3.2V7.2Z" stroke="currentColor" stroke-width="1.6" />
                      <path d="M10 4v12" stroke="currentColor" stroke-width="1.6" />
                      <path d="m5.2 7.2 4.8 3 4.8-3" stroke="currentColor" stroke-width="1.6" />
                    </svg>
                  </div>
                  <div>
                    <div class="section-eyebrow">
                      教学偏好
                    </div>
                    <h3 class="section-heading">
                      教学偏好
                    </h3>
                  </div>
                </div>
                <p class="section-copy">
                  这些设置会直接影响系统推荐的模板结构、内容风格和输出难度。
                </p>

                <div class="mt-5 grid gap-4 md:grid-cols-2">
                  <label class="info-field info-field-select">
                    <span class="info-label">主要学科</span>
                    <ProfileSelect
                      v-model="profileForm.subject"
                      :options="subjectOptions"
                      allow-custom
                      aria-label="选择主要学科"
                      empty-text="没有找到匹配学科"
                      search-placeholder="搜索学科或直接输入"
                      searchable
                    />
                  </label>

                  <label class="info-field info-field-select">
                    <span class="info-label">适用学段</span>
                    <ProfileSelect
                      v-model="profileForm.gradeBand"
                      :options="gradeOptions"
                      allow-custom
                      aria-label="选择适用学段"
                      empty-text="没有找到匹配学段"
                      search-placeholder="搜索学段或直接输入"
                      searchable
                    />
                  </label>

                  <label class="info-field info-field-select">
                    <span class="info-label">默认模板方向</span>
                    <ProfileSelect
                      v-model="profileForm.templatePreference"
                      :options="templateOptions"
                      aria-label="选择默认模板方向"
                    />
                  </label>

                  <label class="info-field info-field-select">
                    <span class="info-label">共创方式</span>
                    <ProfileSelect
                      v-model="profileForm.collaborationStyle"
                      :options="collaborationOptions"
                      aria-label="选择共创方式"
                    />
                  </label>
                </div>

                <label class="info-field mt-4 block">
                  <span class="info-label">本周课件目标</span>
                  <textarea
                    v-model.trim="profileForm.weeklyGoal"
                    class="info-input min-h-[108px] resize-y"
                    rows="3"
                    placeholder="例如：本周完成 3 套公开课课件迭代"
                  />
                </label>
              </section>

              <div id="sync-status" class="action-bar flex flex-col gap-3 rounded-[24px] p-4 md:flex-row md:items-center md:justify-between" data-profile-section>
                <div>
                  <div class="text-[11px] uppercase tracking-[0.22em] text-black/34">
                    保存状态
                  </div>
                  <p class="mt-2 text-sm leading-7 text-black/56">
                    {{ saveHint }}
                  </p>
                  <p v-if="saveError" class="mt-2 text-sm leading-6 text-rose-600">
                    {{ saveError }}
                  </p>
                </div>

                <div class="flex flex-wrap gap-3">
                  <RouterLink class="capsule-button" to="/studio">
                    返回工作台
                  </RouterLink>
                  <button class="primary-button disabled:cursor-not-allowed disabled:opacity-55" type="submit" :disabled="saveState === 'saving'">
                    保存更改
                  </button>
                </div>
              </div>
            </form>
          </article>
        </section>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue';
import { RouterLink } from 'vue-router';

import { getProfile, updateProfile, type ProfileResponse } from '@/api/backend';
import ProfileSelect from '@/components/profile/ProfileSelect.vue';
import AmbientCanvas from '@/components/shared/AmbientCanvas.vue';
import AppMark from '@/components/shared/AppMark.vue';
import { useSessionStore } from '@/stores/session';

type SelectOption = {
  value: string;
  label: string;
  hint?: string;
};

type SectionId = 'basic-profile' | 'teaching-preferences' | 'sync-status';

const session = useSessionStore();

const templateOptions: SelectOption[] = [
  { value: 'ink', label: '雅墨课堂', hint: '板书感更强，适合知识梳理' },
  { value: 'mist', label: '晨雾实验室', hint: '留白更轻，适合实验讲解' },
  { value: 'atlas', label: '星图启发', hint: '结构清晰，适合公开课呈现' },
  { value: 'amber', label: '暖杏复盘', hint: '适合复习课和研讨复盘' },
];

const subjectOptions: SelectOption[] = [
  { value: '初中数学', label: '初中数学', hint: '函数、几何与题组拆解' },
  { value: '高中数学', label: '高中数学', hint: '函数综合、解析几何与压轴题拆解' },
  { value: '小学数学', label: '小学数学', hint: '概念建立与低龄表达' },
  { value: '初中英语', label: '初中英语', hint: '阅读任务链与语法情境设计' },
  { value: '高中英语', label: '高中英语', hint: '读写结合与高阶表达训练' },
  { value: '初中物理', label: '初中物理', hint: '实验过程与模型图示' },
  { value: '高中物理', label: '高中物理', hint: '模型建构、图像分析与综合推导' },
  { value: '初中化学', label: '初中化学', hint: '实验现象、流程卡与概念辨析' },
  { value: '高中化学', label: '高中化学', hint: '反应原理与实验设计讲解' },
  { value: '初中语文', label: '初中语文', hint: '文本细读与课堂任务推进' },
  { value: '高中语文', label: '高中语文', hint: '主题群文与高阶思辨表达' },
  { value: '语文教研', label: '语文教研', hint: '文本细读与任务链设计' },
  { value: '信息技术', label: '信息技术', hint: '项目式任务与数字工具演示' },
  { value: '科学探究', label: '科学探究', hint: '跨学科主题与实验活动组织' },
  { value: '教师培训', label: '教师培训', hint: '研修汇报与培训共创' },
];

const gradeOptions: SelectOption[] = [
  { value: '小学低段', label: '小学低段', hint: '更偏向启蒙与图形化表达' },
  { value: '小学中段', label: '小学中段', hint: '适合概念搭桥与课堂互动练习' },
  { value: '小学高段', label: '小学高段', hint: '适合概念迁移和综合练习' },
  { value: '六年级衔接', label: '六年级衔接', hint: '适合小升初过渡与能力搭桥' },
  { value: '七年级', label: '七年级', hint: '适合概念起步与结构化建立' },
  { value: '八年级', label: '八年级', hint: '适合方法巩固与题型延展' },
  { value: '八年级三班', label: '八年级三班', hint: '自动识取的授课班级' },
  { value: '九年级', label: '九年级', hint: '适合复习提炼与中考备考' },
  { value: '七至九年级', label: '七至九年级', hint: '适合结构化推导和题型变式' },
  { value: '高一', label: '高一', hint: '适合高中阶段起步与模型迁移' },
  { value: '高二', label: '高二', hint: '适合专题整合与难点突破' },
  { value: '高三', label: '高三', hint: '适合总复习、套题讲评与冲刺' },
  { value: '跨学科研修', label: '跨学科研修', hint: '更重展示与教研协作' },
];

const collaborationOptions: SelectOption[] = [
  { value: '逐页共创', label: '逐页共创', hint: '边生成边讨论，过程可控' },
  { value: '先出结构再细化', label: '先出结构再细化', hint: '先确定框架，再打磨内容' },
  { value: '先保留草稿后集中修订', label: '先保留草稿后集中修订', hint: '适合快速铺陈后统一收口' },
];

const profileForm = reactive({
  name: '刘昊洋',
  role: '历史教师',
  school: '海州实验中学',
  city: '上海·浦东新区',
  email: 'demo@school.edu.cn',
  phone: '+86 138 0000 1024',
  bio: '任教八年级三班历史课，偏好问题驱动、留白充足和板书协同的页面结构。',
  subject: '初中历史',
  gradeBand: '八年级三班',
  templatePreference: 'atlas',
  collaborationStyle: '逐页共创',
  weeklyGoal: '完成《虎门销烟》教案与课件大纲共创，确认内容后再生成教案和演示文件。',
});

const selectedTemplateLabel = computed(
  () => templateOptions.find((template) => template.value === profileForm.templatePreference)?.label ?? '未设置',
);
const sectionLinks: { id: SectionId; label: string; description: string }[] = [
  { id: 'basic-profile', label: '基础资料', description: '身份与联系方式' },
  { id: 'teaching-preferences', label: '教学偏好', description: '学科、学段与模板' },
  { id: 'sync-status', label: '保存与同步', description: '提交修改并同步工作台' },
];

const profileCompletion = computed(() => {
  const checklist = [
    profileForm.name,
    profileForm.role,
    profileForm.school,
    profileForm.city,
    profileForm.email,
    profileForm.phone,
    profileForm.bio,
    profileForm.subject,
    profileForm.gradeBand,
    profileForm.templatePreference,
    profileForm.collaborationStyle,
    profileForm.weeklyGoal,
  ];

  const completed = checklist.filter(Boolean).length;
  return Math.round((completed / checklist.length) * 100);
});

const lastSavedLabel = ref('3 分钟前');
const saveState = ref<'idle' | 'saving' | 'saved' | 'error'>('idle');
const saveError = ref('');
const activeSectionId = ref<SectionId>('basic-profile');

const teachingStyleLabel = computed(() => {
  const rules = [
    { pattern: /问题驱动/u, label: '问题驱动' },
    { pattern: /互动/u, label: '互动引导' },
    { pattern: /留白/u, label: '启发式' },
    { pattern: /板书/u, label: '板书协同' },
  ];

  return rules.find((rule) => rule.pattern.test(profileForm.bio))?.label ?? '结构清晰';
});

const outputPreferenceLabel = computed(() => {
  const preferenceByTemplate: Record<string, string> = {
    ink: '板书梳理型',
    mist: '实验引导型',
    atlas: '互动展示型',
    amber: '复盘研讨型',
  };

  return preferenceByTemplate[profileForm.templatePreference] ?? selectedTemplateLabel.value;
});

const aiUnderstandingSummary = computed(
  () =>
    `系统将优先生成适合${profileForm.gradeBand}的${profileForm.subject}内容，版式偏向${outputPreferenceLabel.value}，并保留${teachingStyleLabel.value}的课堂节奏。`,
);

let saveTimer: number | undefined;
let sectionObserver: IntersectionObserver | undefined;

const saveHint = computed(() =>
  saveState.value === 'saved'
    ? '资料已保存，新的偏好设置会同步到模板推荐与工作台默认上下文。'
    : `上次同步：${lastSavedLabel.value}`,
);

function scrollToSection(sectionId: SectionId) {
  activeSectionId.value = sectionId;
  document.getElementById(sectionId)?.scrollIntoView({
    behavior: 'smooth',
    block: 'start',
  });
}

function applyProfile(profile: ProfileResponse) {
  Object.assign(profileForm, {
    name: profile.name ?? '',
    role: profile.role ?? '',
    school: profile.school ?? '',
    city: profile.city ?? '',
    email: profile.email ?? '',
    phone: profile.phone ?? '',
    bio: profile.bio ?? '',
    subject: profile.subject ?? '',
    gradeBand: profile.gradeBand ?? '',
    templatePreference: profile.templatePreference ?? 'atlas',
    collaborationStyle: profile.collaborationStyle ?? '',
    weeklyGoal: profile.weeklyGoal ?? '',
  });
  session.profileCompletion = profile.profileCompletion;
}

async function loadProfile() {
  await session.restoreSession();

  if (!session.isAuthenticated) {
    return;
  }

  try {
    applyProfile(await getProfile());
    saveError.value = '';
  } catch (error) {
    saveState.value = 'error';
    saveError.value = error instanceof Error ? error.message : '个人资料加载失败，请确认后端已启动';
  }
}

async function saveProfile() {
  saveState.value = 'saving';
  saveError.value = '';

  await session.restoreSession();

  if (!session.isAuthenticated) {
    saveState.value = 'error';
    saveError.value = '请先登录，再保存个人资料';
    return;
  }

  try {
    const profile = await updateProfile({
      name: profileForm.name,
      role: profileForm.role,
      school: profileForm.school,
      city: profileForm.city,
      email: profileForm.email,
      phone: profileForm.phone,
      bio: profileForm.bio,
      subject: profileForm.subject,
      gradeBand: profileForm.gradeBand,
      templatePreference: profileForm.templatePreference,
      collaborationStyle: profileForm.collaborationStyle,
      weeklyGoal: profileForm.weeklyGoal,
    });
    applyProfile(profile);
  } catch (error) {
    saveState.value = 'error';
    saveError.value = error instanceof Error ? error.message : '个人资料保存失败，请确认后端已启动';
    return;
  }

  saveState.value = 'saved';
  lastSavedLabel.value = '刚刚';

  if (saveTimer) {
    window.clearTimeout(saveTimer);
  }

  saveTimer = window.setTimeout(() => {
    saveState.value = 'idle';
    lastSavedLabel.value = '1 分钟前';
  }, 2400);
}

onMounted(() => {
  void loadProfile();

  const sections = Array.from(document.querySelectorAll<HTMLElement>('[data-profile-section]'));

  if (sections.length === 0) {
    return;
  }

  sectionObserver = new IntersectionObserver(
    (entries) => {
      const visibleEntries = entries
        .filter((entry) => entry.isIntersecting)
        .sort((left, right) => right.intersectionRatio - left.intersectionRatio);

      const visibleSectionId = visibleEntries[0]?.target.getAttribute('id') as SectionId | null;

      if (visibleSectionId) {
        activeSectionId.value = visibleSectionId;
      }
    },
    {
      rootMargin: '-20% 0px -55% 0px',
      threshold: [0.2, 0.45, 0.7],
    },
  );

  sections.forEach((section) => sectionObserver?.observe(section));
});

onBeforeUnmount(() => {
  sectionObserver?.disconnect();
});
</script>

<style scoped>
.top-header {
  background:
    radial-gradient(circle at top left, rgba(255, 255, 255, 0.92), transparent 42%),
    linear-gradient(145deg, rgba(255, 255, 255, 0.84), rgba(247, 244, 238, 0.78));
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.86),
    0 22px 50px rgba(20, 20, 20, 0.06);
}

.brand-mark {
  border: 1px solid rgba(20, 20, 20, 0.08);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.92), rgba(246, 243, 236, 0.86)),
    rgba(255, 255, 255, 0.8);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.breadcrumb-link {
  color: rgba(20, 20, 20, 0.52);
  transition: color 160ms ease;
}

.breadcrumb-link:hover {
  color: rgba(20, 20, 20, 0.78);
}

.header-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  border: 1px solid rgba(29, 46, 69, 0.1);
  background: rgba(29, 46, 69, 0.06);
  padding: 0.45rem 0.8rem;
  color: rgba(29, 46, 69, 0.72);
  font-size: 0.76rem;
  font-weight: 600;
}

.top-nav-link {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 2.9rem;
  border: 1px solid rgba(20, 20, 20, 0.08);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.68);
  padding: 0 1rem;
  color: rgba(20, 20, 20, 0.68);
  font-size: 0.92rem;
  font-weight: 500;
  transition: transform 160ms ease, border-color 160ms ease, background-color 160ms ease, color 160ms ease;
}

.top-nav-link:hover {
  border-color: rgba(20, 20, 20, 0.18);
  background: rgba(255, 255, 255, 0.9);
  color: rgba(20, 20, 20, 0.84);
  transform: translateY(-1px);
}

.top-nav-link-active {
  border-color: rgba(29, 46, 69, 0.18);
  background: #1d2e45;
  color: rgba(255, 255, 255, 0.94);
  box-shadow: 0 14px 30px rgba(29, 46, 69, 0.16);
}

.profile-identity-card {
  background:
    radial-gradient(circle at top left, rgba(255, 255, 255, 0.92), transparent 42%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.84), rgba(247, 244, 238, 0.82));
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    0 24px 60px rgba(20, 20, 20, 0.06);
}

.profile-avatar {
  height: 78px;
  width: 78px;
  overflow: hidden;
  border-radius: 26px;
  border: 1px solid rgba(20, 20, 20, 0.1);
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 18px 30px rgba(24, 34, 50, 0.18);
}

.profile-avatar img {
  display: block;
  height: 100%;
  width: 100%;
  object-fit: cover;
}

.profile-kicker {
  font-size: 0.7rem;
  letter-spacing: 0.22em;
  text-transform: uppercase;
}

.profile-kicker-soft {
  color: rgba(20, 20, 20, 0.36);
}

.profile-chip-row {
  display: flex;
  flex-wrap: wrap;
  gap: 0.55rem;
}

.profile-chip {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  border: 1px solid rgba(20, 20, 20, 0.08);
  background: rgba(255, 255, 255, 0.82);
  padding: 0.45rem 0.75rem;
  color: rgba(20, 20, 20, 0.62);
  font-size: 0.78rem;
  font-weight: 600;
}

.sidebar-module {
  border: 1px solid rgba(20, 20, 20, 0.08);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.88), rgba(248, 245, 239, 0.82)),
    rgba(255, 255, 255, 0.78);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.82);
}

.sidebar-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  color: rgba(20, 20, 20, 0.38);
  font-size: 0.68rem;
  font-weight: 700;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.completion-pill {
  display: inline-flex;
  min-width: 92px;
  flex-direction: column;
  align-items: flex-end;
  border-radius: 20px;
  border: 1px solid rgba(20, 20, 20, 0.08);
  background: rgba(255, 255, 255, 0.78);
  padding: 0.7rem 0.85rem;
}

.completion-pill span {
  color: rgba(20, 20, 20, 0.42);
  font-size: 0.68rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.completion-pill strong {
  margin-top: 0.3rem;
  color: rgba(20, 20, 20, 0.88);
  font-size: 1rem;
  font-weight: 700;
}

.completion-pill-compact {
  min-width: 86px;
}

.anchor-link {
  display: flex;
  width: 100%;
  align-items: center;
  gap: 0.85rem;
  border: 1px solid rgba(20, 20, 20, 0.08);
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.84);
  padding: 0.8rem 0.85rem;
  text-align: left;
  transition: border-color 160ms ease, background-color 160ms ease, transform 160ms ease, box-shadow 160ms ease;
}

.anchor-link:hover {
  border-color: rgba(20, 20, 20, 0.18);
  background: rgba(255, 255, 255, 0.96);
  transform: translateY(-1px);
}

.anchor-link-active {
  border-color: rgba(29, 46, 69, 0.18);
  background: linear-gradient(90deg, rgba(29, 46, 69, 0.1), rgba(29, 46, 69, 0.04));
  box-shadow: 0 14px 28px rgba(29, 46, 69, 0.08);
}

.anchor-link-marker {
  height: 0.55rem;
  width: 0.55rem;
  flex: none;
  border-radius: 999px;
  background: rgba(20, 20, 20, 0.16);
}

.anchor-link-active .anchor-link-marker {
  background: #1d2e45;
  box-shadow: 0 0 0 5px rgba(29, 46, 69, 0.08);
}

.anchor-link-copy {
  display: flex;
  min-width: 0;
  flex: 1;
  flex-direction: column;
}

.anchor-link-label {
  color: rgba(20, 20, 20, 0.84);
  font-size: 0.92rem;
  font-weight: 600;
}

.anchor-link-note {
  margin-top: 0.18rem;
  color: rgba(20, 20, 20, 0.48);
  font-size: 0.72rem;
  line-height: 1.5;
}

.anchor-link-state {
  color: rgba(20, 20, 20, 0.42);
  font-size: 0.7rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.snapshot-grid {
  display: grid;
  gap: 0.65rem;
}

.snapshot-metric {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  border: 1px solid rgba(20, 20, 20, 0.06);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.72);
  padding: 0.8rem 0.9rem;
}

.snapshot-metric span {
  color: rgba(20, 20, 20, 0.42);
  font-size: 0.78rem;
}

.snapshot-metric strong {
  color: rgba(20, 20, 20, 0.84);
  font-size: 0.86rem;
  font-weight: 700;
  text-align: right;
}

.snapshot-summary {
  border-top: 1px solid rgba(20, 20, 20, 0.08);
  padding-top: 1rem;
}

.snapshot-summary-label {
  color: rgba(20, 20, 20, 0.38);
  font-size: 0.68rem;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.editor-shell {
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(circle at top right, rgba(255, 255, 255, 0.54), transparent 26%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.78), rgba(247, 244, 239, 0.74));
}

.editor-shell::before {
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(20, 20, 20, 0.12), transparent);
  content: '';
}

.impact-card {
  min-width: 250px;
  border: 1px solid rgba(20, 20, 20, 0.08);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.9), rgba(249, 246, 241, 0.84)),
    rgba(255, 255, 255, 0.8);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.82),
    0 14px 32px rgba(20, 20, 20, 0.05);
}

.summary-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
}

.summary-row span {
  color: rgba(20, 20, 20, 0.42);
  font-size: 0.78rem;
}

.summary-row strong {
  color: rgba(20, 20, 20, 0.82);
  font-size: 0.9rem;
  font-weight: 600;
  text-align: right;
}

.editor-section {
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(20, 20, 20, 0.08);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.88), rgba(249, 246, 240, 0.8)),
    rgba(255, 255, 255, 0.76);
  border-radius: 28px;
  padding: 1.45rem;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.72),
    0 18px 38px rgba(20, 20, 20, 0.04);
}

.editor-section::before {
  position: absolute;
  left: 1.4rem;
  right: 1.4rem;
  top: 0;
  height: 3px;
  border-radius: 999px;
  background: linear-gradient(90deg, rgba(29, 46, 69, 0.55), rgba(86, 103, 125, 0.14));
  content: '';
}

[data-profile-section] {
  scroll-margin-top: 1.25rem;
}

.section-band {
  display: inline-flex;
  align-items: center;
  gap: 0.9rem;
  border-radius: 22px;
  background: linear-gradient(90deg, rgba(29, 46, 69, 0.08), rgba(29, 46, 69, 0.03));
  padding: 0.8rem 1rem;
}

.section-icon {
  display: grid;
  height: 2.4rem;
  width: 2.4rem;
  place-items: center;
  border-radius: 16px;
  background: #1d2e45;
  color: rgba(255, 255, 255, 0.94);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.2),
    0 12px 24px rgba(29, 46, 69, 0.14);
}

.section-icon svg {
  height: 1.1rem;
  width: 1.1rem;
}

.section-icon-alt {
  background: linear-gradient(145deg, #42556f, #1d2e45);
}

.section-eyebrow {
  font-size: 0.68rem;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: rgba(20, 20, 20, 0.46);
}

.section-heading {
  margin-top: 0.35rem;
  font-size: 1.6rem;
  font-weight: 600;
  letter-spacing: -0.03em;
  color: rgba(20, 20, 20, 0.9);
}

.section-copy {
  margin-top: 0.55rem;
  max-width: 38rem;
  color: rgba(20, 20, 20, 0.56);
  font-size: 0.95rem;
  line-height: 1.8;
}

.info-field {
  position: relative;
  overflow: visible;
  display: block;
  border: 1px solid rgba(20, 20, 20, 0.12);
  border-radius: 22px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.94), rgba(248, 245, 239, 0.86)),
    rgba(255, 255, 255, 0.84);
  padding: 0.95rem 1rem;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.82);
  transition: border-color 180ms ease, box-shadow 180ms ease, transform 180ms ease, background-color 180ms ease;
}

.info-field::after {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.32), transparent 38%);
  content: '';
  opacity: 0.7;
  pointer-events: none;
}

.info-field:hover {
  border-color: rgba(20, 20, 20, 0.22);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.86),
    0 12px 24px rgba(20, 20, 20, 0.04);
}

.info-field:focus-within {
  border-color: rgba(29, 46, 69, 0.48);
  box-shadow:
    0 0 0 5px rgba(29, 46, 69, 0.12),
    0 14px 28px rgba(29, 46, 69, 0.08);
  transform: translateY(-1px);
}

.info-label {
  display: inline-block;
  font-size: 0.7rem;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: rgba(20, 20, 20, 0.52);
  font-weight: 700;
}

.info-input {
  margin-top: 0.55rem;
  width: 100%;
  border: 0;
  background: transparent;
  color: rgba(20, 20, 20, 0.88);
  font-size: 0.98rem;
  line-height: 1.55;
  outline: 0;
}

.info-field input.info-input {
  min-height: 2.75rem;
}

.info-field textarea.info-input {
  margin-top: 0.8rem;
  line-height: 1.7;
}

.info-field-select {
  z-index: 1;
}

.info-field-select:focus-within {
  z-index: 12;
  transform: none;
  box-shadow:
    0 0 0 1px rgba(29, 46, 69, 0.18),
    0 16px 32px rgba(29, 46, 69, 0.06);
}

.info-field-select::after {
  display: none;
}

.info-input::placeholder {
  color: rgba(20, 20, 20, 0.34);
}

.action-bar {
  border: 1px solid rgba(20, 20, 20, 0.08);
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.88), rgba(248, 245, 239, 0.84)),
    rgba(255, 255, 255, 0.76);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.82),
    0 16px 34px rgba(20, 20, 20, 0.05);
}

@media (max-width: 767px) {
  .top-nav-link {
    min-height: 2.65rem;
  }

  .profile-avatar {
    height: 68px;
    width: 68px;
    border-radius: 22px;
    font-size: 1.3rem;
  }

  .completion-pill {
    min-width: 82px;
  }

  .editor-section {
    padding: 1rem;
  }

  .section-band {
    width: 100%;
  }

  .impact-card {
    min-width: 0;
  }
}

@media (min-width: 1600px) {
  .profile-identity-card {
    padding: 1.75rem;
  }

  .profile-avatar {
    height: 88px;
    width: 88px;
    font-size: 1.7rem;
  }

  .anchor-link {
    padding: 0.9rem 0.95rem;
  }

  .editor-shell {
    padding: 2rem;
  }

  .editor-section {
    padding: 1.7rem;
  }

  .section-heading {
    font-size: 1.75rem;
  }
}

</style>
