
<template>
  <div class="auth-page relative h-[100dvh] overflow-hidden">
    <AmbientCanvas />

    <div class="page-grain pointer-events-none absolute inset-0" />
    <div class="pointer-events-none absolute -left-28 top-[-92px] h-[390px] w-[390px] rounded-full bg-white/70 blur-3xl" />
    <div class="pointer-events-none absolute right-[-160px] top-[20%] h-[430px] w-[430px] rounded-full bg-[rgba(48,79,125,0.08)] blur-3xl" />
    <div class="pointer-events-none absolute bottom-[-120px] left-[20%] h-[340px] w-[340px] rounded-full bg-white/62 blur-3xl" />

    <main class="relative mx-auto grid h-full w-full max-w-[1500px] items-center gap-6 px-5 py-3 md:px-8 lg:items-stretch lg:grid-cols-[minmax(0,1.16fr)_minmax(0,0.84fr)] lg:px-10">
      <section class="left-stage relative z-[1] hidden lg:flex lg:h-full lg:flex-col lg:justify-start lg:gap-4 lg:py-0">
        <div class="left-viewport">
          <div class="left-canvas">
            <div class="max-w-[590px]">
              <AppMark />

              <p class="system-kicker mt-6">教师工作台入口</p>

              <h1 class="hero-title mt-7 max-w-[470px] text-[2.72rem] leading-[1.11] tracking-[-0.031em] text-black/[0.9]">
                认证后，进入你的
                <br />
                智能课件共创工作台
              </h1>

              <p class="hero-copy mt-3 max-w-[480px] text-[0.985rem] leading-[1.7rem] text-black/[0.74]">
                上传资料、生成初稿、对话修订与局部迭代，
                <br />
                把课件创作流程变成持续协作的工作流。
              </p>

              <div class="value-cards-fade mt-5 grid gap-3 sm:grid-cols-4">
                <article
                  v-for="(item, index) in valueCards"
                  :key="item.title"
                  class="value-card"
                  :class="index === 0 ? 'sm:col-span-2 value-card-main' : 'value-card-sub'"
                >
                  <div class="value-label">{{ item.label }}</div>
                  <div class="value-title">{{ item.title }}</div>
                  <p class="value-copy">{{ item.description }}</p>
                </article>
              </div>

              <div class="flow-track mt-[18px] inline-flex flex-wrap items-center gap-2.5 text-[0.8rem] tracking-[0.02em] text-black/[0.66]">
                <template v-for="(step, index) in flowSteps" :key="step">
                  <span class="flow-step">{{ step }}</span>
                  <span v-if="index < flowSteps.length - 1" class="flow-arrow">→</span>
                </template>
              </div>

              <p class="trust-hint mt-2 inline-flex items-center gap-3 text-[0.82rem] text-black/[0.58]">
                <span class="trust-dot" />
                资料与会话内容全程加密，支持教师账号分级管理
              </p>
            </div>

            <div class="preview-wrap relative mt-2">
              <div
                class="workspace-preview rounded-[34px] p-4"
                :class="[`assistant-${assistantState}`]"
                @mouseenter="previewHovered = true"
                @mouseleave="previewHovered = false"
              >
                <header class="preview-head">
                  <div>
                    <div class="preview-kicker">实时工作台</div>
                    <div class="preview-title">智能课件共创面板</div>
                  </div>
                  <div class="preview-status">
                    <span class="status-dot" />
                    已就绪
                  </div>
                </header>

                <div class="preview-grid mt-4 grid gap-3 md:grid-cols-[220px_minmax(0,1fr)]">
                  <aside class="preview-panel">
                    <div class="panel-title">素材输入</div>
                    <div class="mt-3 space-y-2">
                      <div
                        v-for="item in uploadItems"
                        :key="item"
                        class="asset-row"
                      >
                        <span class="asset-dot" />
                        <span>{{ item }}</span>
                      </div>
                    </div>

                    <div class="panel-title mt-5">权限状态</div>
                    <div class="status-chip mt-3">教师权限 / 已加密</div>
                  </aside>

                  <section class="preview-panel">
                    <div class="chat-bubble user-bubble">先生成一版 40 分钟公开课结构，重点突出课堂互动。</div>
                    <div class="chat-bubble ai-bubble mt-3">已生成初稿。你可以直接指定“第 3 页重写”或“练习页加强难度梯度”。</div>

                    <div class="panel-title mt-4">输出结构</div>
                    <div class="mt-3 grid gap-2 sm:grid-cols-3">
                      <div
                        v-for="item in outlineCards"
                        :key="item.title"
                        class="outline-card"
                      >
                        <div class="outline-index">{{ item.index }}</div>
                        <div class="outline-title">{{ item.title }}</div>
                        <div class="outline-meta">{{ item.meta }}</div>
                      </div>
                    </div>
                  </section>
                </div>

                <footer class="preview-foot mt-4">
                  <div class="prompt-shell">输入指令：把导入页改成问题导向结构…</div>
                  <button class="preview-action" type="button">生成下一版</button>
                </footer>
              </div>
            </div>
          </div>
        </div>

      </section>

      <section class="auth-zone relative z-[1] mx-auto w-full max-w-[540px] lg:mr-0 lg:h-full">
        <div class="mb-6 lg:hidden">
          <AppMark />
          <h1 class="hero-title mt-6 max-w-[350px] text-[2.04rem] leading-[1.1] tracking-[-0.03em] text-black/[0.9]">
            认证后，进入你的
            <br />
            智能课件共创工作台
          </h1>
          <p class="hero-copy mt-4 max-w-[390px] text-sm leading-[1.66rem] text-black/[0.72]">
            上传资料、生成初稿、对话修订与局部迭代，持续推进你的课件创作流程。
          </p>
        </div>

        <article class="auth-orbit card-float" :class="`auth-mode-${mode}`">
          <div class="auth-shell">
            <header class="auth-header">
              <div class="system-kicker text-black/[0.42]">安全登录</div>
              <h2 class="mt-3 text-[2.02rem] font-medium leading-[1.06] tracking-[-0.03em] text-black/[0.92]">
                账号认证
              </h2>
              <Transition name="head-fade" mode="out-in">
                <p :key="`${mode}-${entryReason}`" class="auth-mode-copy mt-2 max-w-[340px] text-[0.92rem] leading-[1.58rem] text-black/[0.56]">
                  {{ authModeCopy }}
                </p>
              </Transition>
            </header>

            <div class="segmented-shell mt-5">
              <div class="segmented-slider" :style="segmentStyle" />
              <button type="button" class="segment-btn" :class="mode === 'login' ? 'text-black/[0.9]' : 'text-black/[0.5]'" :disabled="isSwitching" @click="switchMode('login')">登录</button>
              <button type="button" class="segment-btn" :class="mode === 'register' ? 'text-black/[0.9]' : 'text-black/[0.5]'" :disabled="isSwitching" @click="switchMode('register')">注册</button>
            </div>

            <div class="login-method-slot mt-3">
              <div class="segmented-shell segmented-shell-mini login-method-switch" :class="{ 'is-hidden': mode !== 'login' }" :aria-hidden="mode !== 'login'">
                <div class="segmented-slider" :style="loginMethodSegmentStyle" />
                <button type="button" class="segment-btn segment-btn-mini" :class="loginMethod === 'password' ? 'text-black/[0.9]' : 'text-black/[0.5]'" :disabled="isSwitching || mode !== 'login'" @click="switchLoginMethod('password')">密码登录</button>
                <button type="button" class="segment-btn segment-btn-mini text-black/[0.34]" disabled title="验证码登录暂未接入后端">验证码登录（暂未开放）</button>
              </div>
            </div>

            <form ref="authFormRef" class="auth-form orbit-form" @submit.prevent="goStudio" @focusin="onFormFocusIn" @focusout="onFormFocusOut">
              <div class="orbit-field-group">
                <div class="assistant-float auth-orb-anchor" :class="[assistantModeClass]" :style="orbAnchorStyle" aria-hidden="true">
                  <div class="assistant-orb" :class="[`assistant-${assistantState}`]">
                    <span class="orb-halo" />
                    <span class="orb-ring orb-ring-a" />
                    <span class="orb-ring orb-ring-b" />
                    <span class="orb-ring orb-ring-c" />
                    <span class="orb-particle particle-a" />
                    <span class="orb-particle particle-b" />

                    <div class="orb-body">
                      <span class="orb-sheen orb-sheen-top" />
                      <span class="orb-sheen orb-sheen-bottom" />
                      <span class="orb-star orb-star-main" />
                      <span class="orb-star orb-star-mini" />
                    </div>
                  </div>
                </div>

                <div class="orbit-field-track" :class="`phase-${orbitPhase}`" :style="orbitTrackStyle">
                  <div v-for="field in orbitFieldList" :key="field.key" class="orbit-field-row" :class="field.active ? 'slot-active' : 'slot-inactive'" :style="field.style" :data-key="field.key">
                    <label class="field-shell orbit-field-shell">
                      <span class="field-label">{{ field.label }}</span>

                      <template v-if="field.key === 'name'">
                        <input v-model.trim="form.name" type="text" autocomplete="name" class="field-input" :placeholder="field.placeholder" :disabled="!field.active" :tabindex="field.active ? 0 : -1" />
                      </template>

                      <template v-else-if="field.key === 'email'">
                        <input v-model.trim="form.email" type="email" autocomplete="email" class="field-input" :placeholder="field.placeholder" :disabled="!field.active" :tabindex="field.active ? 0 : -1" />
                      </template>

                      <template v-else-if="field.key === 'emailCode'">
                        <div class="field-code-row">
                          <input v-model.trim="form.emailCode" type="text" inputmode="numeric" autocomplete="one-time-code" class="field-input field-input-code" :placeholder="field.placeholder" :disabled="!field.active" :tabindex="field.active ? 0 : -1" />
                          <button type="button" class="field-code-btn" :disabled="!field.active" @click="showUnavailable('验证码接口暂未接入，请先使用邮箱密码登录。')">发送验证码</button>
                        </div>
                      </template>

                      <template v-else-if="field.key === 'password'">
                        <input v-model="form.password" type="password" :autocomplete="mode === 'register' ? 'new-password' : 'current-password'" class="field-input" :placeholder="field.placeholder" :disabled="!field.active" :tabindex="field.active ? 0 : -1" />
                      </template>

                      <template v-else>
                        <input v-model="form.confirmPassword" type="password" autocomplete="new-password" class="field-input" :placeholder="field.placeholder" :disabled="!field.active" :tabindex="field.active ? 0 : -1" />
                      </template>
                    </label>
                  </div>
                </div>
              </div>

              <Transition name="hint-fade">
                <p v-if="isPasswordMismatch" class="mt-1 text-xs text-rose-600">两次输入的密码不一致，请检查后重试。</p>
              </Transition>

              <div class="assist-row mt-4 flex flex-col gap-3 text-sm text-black/[0.54] sm:flex-row sm:items-start sm:justify-between">
                <template v-if="mode === 'login'">
                  <label class="inline-flex cursor-pointer items-center gap-2">
                    <input v-model="form.remember" type="checkbox" class="h-4 w-4 rounded border-black/30 accent-[color:var(--brand-600)]" />
                    <span>记住我</span>
                  </label>
                  <button type="button" class="transition-colors duration-200 hover:text-black/[0.82]" @click="showUnavailable(loginMethod === 'password' ? '密码找回暂未接入，请先使用已有密码或注册新账号。' : '验证码登录暂未接入，请先使用密码登录。')">
                    {{ loginMethod === 'password' ? '忘记密码？' : '收不到验证码？' }}
                  </button>
                </template>

                <template v-else>
                  <label class="inline-flex cursor-pointer items-start gap-2 leading-6 text-black/[0.58]">
                    <input v-model="form.acceptTerms" type="checkbox" class="mt-1 h-4 w-4 rounded border-black/30 accent-[color:var(--brand-600)]" />
                    <span>
                      我已阅读并同意
                      <RouterLink class="font-medium text-black/[0.7] transition-colors duration-200 hover:text-black/[0.88]" to="/templates">服务协议</RouterLink>
                    </span>
                  </label>
                  <button type="button" class="whitespace-nowrap transition-colors duration-200 hover:text-black/[0.82]" :disabled="isSwitching" @click="switchMode('login')">已有账号？登录</button>
                </template>
              </div>

                    <p v-if="authError" class="w-full text-right text-xs text-rose-600">{{ authError }}</p>
                    <button type="submit" class="auth-primary disabled:cursor-not-allowed disabled:opacity-50" :disabled="!formReady || isSubmitting">
                      {{ isSubmitting ? '正在连接……' : submitLabel }}
                    </button>
            </form>

            <div class="secondary-area mt-4 space-y-2.5 border-t border-black/10 pt-4">
              <button type="button" class="secondary-btn" @click="showUnavailable('学校统一身份认证暂未接入，请先使用邮箱密码登录。')">使用学校统一身份认证</button>
              <RouterLink :to="redirectTarget" class="secondary-btn secondary-btn-soft">先浏览界面（不能生成）</RouterLink>
            </div>

            <p class="policy-copy mt-6 text-[11px] leading-6 text-black/[0.2]">
              继续即表示你同意
              <RouterLink class="font-medium text-black/[0.54] transition-colors duration-200 hover:text-black/[0.84]" to="/templates">服务条款</RouterLink>
              与
              <RouterLink class="font-medium text-black/[0.54] transition-colors duration-200 hover:text-black/[0.84]" to="/templates">隐私政策</RouterLink>
            </p>
          </div>
        </article>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue';
import { RouterLink, useRoute, useRouter } from 'vue-router';

import AmbientCanvas from '@/components/shared/AmbientCanvas.vue';
import AppMark from '@/components/shared/AppMark.vue';
import { useSessionStore } from '@/stores/session';

const route = useRoute();
const router = useRouter();
const session = useSessionStore();
const mode = ref<'login' | 'register'>('login');
const loginMethod = ref<'password' | 'code'>('password');
const lastLoginMethod = ref<'password' | 'code'>('password');
const orbitPhase = ref<'expanded' | 'collapsing' | 'expanding' | 'collapsing-secondary' | 'expanding-secondary'>('expanded');
const isSwitching = ref(false);
const isSubmitting = ref(false);
const authError = ref('');

const form = reactive({
  name: '',
  email: '',
  emailCode: '',
  password: '',
  confirmPassword: '',
  remember: true,
  acceptTerms: false,
});

const flowSteps = ['上传资料', '生成初稿', '智能共创修订', '导出课件'];

const valueCards = [
  { label: '素材', title: '多模态输入', description: '支持文档、图片与课堂素材统一导入。' },
  { label: '共创', title: '对话式修订', description: '像与助教协作一样逐页修改课件内容。' },
  { label: '安全', title: '权限与安全', description: '教师账号隔离管理，资料链路全程加密。' },
];

const uploadItems = ['课程标准文档', '课堂案例图片 6 张', '上一版教案'];
const outlineCards = [
  { index: '01', title: '导入与问题', meta: '3 分钟' },
  { index: '02', title: '概念建构', meta: '10 分钟' },
  { index: '03', title: '课堂练习', meta: '12 分钟' },
];

const authFormRef = ref<HTMLFormElement | null>(null);
const previewHovered = ref(false);
const formFocused = ref(false);

type OrbitFieldKey = 'name' | 'email' | 'emailCode' | 'password' | 'confirmPassword';
const allFieldKeys: OrbitFieldKey[] = ['name', 'email', 'emailCode', 'password', 'confirmPassword'];

const orbitFieldMeta: Record<OrbitFieldKey, { label: string; placeholder: string }> = {
  name: { label: '姓名', placeholder: '请输入你的姓名' },
  email: { label: '邮箱', placeholder: '请输入学校邮箱' },
  emailCode: { label: '邮箱验证码', placeholder: '请输入 6 位验证码' },
  password: { label: '密码', placeholder: '请输入登录密码' },
  confirmPassword: { label: '确认密码', placeholder: '再次输入密码' },
};

const orbitCenter = { x: -24, y: 138 };
const orbitRadius = { x: 152, y: 188 };
const orbitVerticalStep = 82;
const registerTrack = [
  { level: -1.5, width: 342 },
  { level: -0.5, width: 356 },
  { level: 0.5, width: 356 },
  { level: 1.5, width: 342 },
] as const;
const loginTrack = [
  { level: -0.5, width: 338 },
  { level: 0.5, width: 338 },
] as const;

type AssistantState = 'standby' | 'connecting' | 'connected';

const assistantState = computed<AssistantState>(() => {
  if (previewHovered.value) return 'connected';
  if (formFocused.value) return 'connecting';
  return 'standby';
});

const assistantModeClass = computed(() => (mode.value === 'register' ? 'assistant-mode-register' : 'assistant-mode-login'));

const segmentStyle = computed(() => ({
  width: 'calc(50% - 0.25rem)',
  transform: mode.value === 'login' ? 'translateX(0.25rem)' : 'translateX(calc(100% + 0.25rem))',
}));

const loginMethodSegmentStyle = computed(() => ({
  width: 'calc(50% - 0.25rem)',
  transform: loginMethod.value === 'password' ? 'translateX(0.25rem)' : 'translateX(calc(100% + 0.25rem))',
}));

const activeFieldKeys = computed<OrbitFieldKey[]>(() => {
  if (mode.value === 'register') return ['name', 'email', 'password', 'confirmPassword'];
  return loginMethod.value === 'password' ? ['email', 'password'] : ['email', 'emailCode'];
});

const activeOrbitSlots = computed(() => (mode.value === 'register' ? registerTrack : loginTrack));

const fieldSlotMap = computed<Record<OrbitFieldKey, number>>(() => {
  const mapping: Record<OrbitFieldKey, number> = {
    name: -1,
    email: -1,
    emailCode: -1,
    password: -1,
    confirmPassword: -1,
  };
  activeFieldKeys.value.forEach((key, index) => {
    mapping[key] = index;
  });
  return mapping;
});

const orbitTrackStyle = computed(
  () =>
    ({
      '--collapse-x': `${orbitCenter.x + 30}px`,
      '--collapse-y': `${orbitCenter.y}px`,
      '--collapse-w': '224px',
    }) as Record<string, string>,
);

const orbAnchorStyle = computed(
  () =>
    ({
      left: `${orbitCenter.x}px`,
      top: `${orbitCenter.y}px`,
    }) as Record<string, string>,
);

const orbitFieldList = computed(() =>
  allFieldKeys.map((key) => {
    const index = fieldSlotMap.value[key];
    const active = index >= 0;
    const slot = active ? activeOrbitSlots.value[index] : null;
    const yOffset = slot ? slot.level * orbitVerticalStep : 0;
    const y = slot ? orbitCenter.y + yOffset : orbitCenter.y;
    const yRatio = Math.min(1, Math.abs(yOffset) / orbitRadius.y);
    const xOffset = Math.sqrt(Math.max(0, 1 - yRatio ** 2)) * orbitRadius.x;
    const x = slot ? orbitCenter.x + xOffset : orbitCenter.x + 56;
    const width = slot ? slot.width : 236;

    return {
      key,
      label: orbitFieldMeta[key].label,
      placeholder: orbitFieldMeta[key].placeholder,
      active,
      style: {
        '--x': `${x}px`,
        '--y': `${y}px`,
        '--w': `${width}px`,
        '--order': `${active ? index : 7}`,
        '--delay': `${active ? index * 52 : 0}ms`,
      } as Record<string, string>,
    };
  }),
);

const isPasswordMismatch = computed(() => mode.value === 'register' && form.confirmPassword.length > 0 && form.password !== form.confirmPassword);

const formReady = computed(() => {
  const emailReady = form.email.trim().length > 0;
  const codeReady = /^\d{6}$/.test(form.emailCode);
  if (mode.value === 'login') {
    return loginMethod.value === 'password' ? emailReady && form.password.length > 0 : emailReady && codeReady;
  }
  return emailReady && form.name.trim().length > 0 && form.password.length >= 8 && form.confirmPassword.length > 0 && form.acceptTerms && !isPasswordMismatch.value;
});

const entryReason = computed(() => (typeof route.query.reason === 'string' ? route.query.reason : ''));
const redirectTarget = computed(() => (typeof route.query.redirect === 'string' ? route.query.redirect : '/'));

const authModeCopy = computed(() => {
  if (entryReason.value) {
    return `为了${entryReason.value}，请先完成教师登录。`;
  }

  return mode.value === 'login' ? '欢迎回来，继续你的课件协作。' : '创建教师工作台，开始智能共创。';
});

const submitLabel = computed(() => {
  if (mode.value === 'register') {
    return '注册并进入工作台';
  }

  return entryReason.value ? '登录并继续' : '进入工作台';
});

const sleep = (ms: number) => new Promise((resolve) => window.setTimeout(resolve, ms));

const runOrbitTransition = async (nextMode: 'login' | 'register', nextMethod?: 'password' | 'code', scope: 'all' | 'secondary' = 'all') => {
  if (isSwitching.value) return;

  const targetMethod = nextMode === 'login' ? (nextMethod ?? lastLoginMethod.value) : loginMethod.value;
  if (mode.value === nextMode && loginMethod.value === targetMethod) return;

  isSwitching.value = true;
  orbitPhase.value = scope === 'secondary' ? 'collapsing-secondary' : 'collapsing';

  await sleep(scope === 'secondary' ? 180 : 240);
  mode.value = nextMode;

  if (nextMode === 'login') {
    loginMethod.value = targetMethod;
    lastLoginMethod.value = targetMethod;
  }

  orbitPhase.value = scope === 'secondary' ? 'expanding-secondary' : 'expanding';
  await sleep(scope === 'secondary' ? 260 : 360);
  orbitPhase.value = 'expanded';
  isSwitching.value = false;
};

const switchMode = (nextMode: 'login' | 'register') => {
  if (nextMode === 'register') {
    runOrbitTransition('register');
    return;
  }
  runOrbitTransition('login', lastLoginMethod.value);
};

const switchLoginMethod = (nextMethod: 'password' | 'code') => {
  if (mode.value !== 'login') return;
  runOrbitTransition('login', nextMethod, 'secondary');
};

const onFormFocusIn = () => {
  formFocused.value = true;
};

const onFormFocusOut = (event: FocusEvent) => {
  const nextFocus = event.relatedTarget as Node | null;
  if (authFormRef.value && nextFocus && authFormRef.value.contains(nextFocus)) return;
  formFocused.value = false;
};

function showUnavailable(message: string) {
  authError.value = message;
}

const goStudio = async () => {
  if (!formReady.value || isSubmitting.value) return;

  authError.value = '';
  isSubmitting.value = true;

  try {
    if (mode.value === 'register') {
      await session.register({
        name: form.name,
        email: form.email,
        password: form.password,
      });
    } else if (loginMethod.value === 'password') {
      await session.login(form.email, form.password);
    } else {
      authError.value = '后端暂未接入验证码登录，请先使用密码登录。';
      return;
    }

    await router.push(redirectTarget.value);
  } catch (error) {
    authError.value = error instanceof Error ? error.message : '登录失败，请检查账号密码。';
  } finally {
    isSubmitting.value = false;
  }
};
</script>

<style scoped>
.auth-page {
  --brand-700: #314f7a;
  --brand-600: #3f5f8f;
  --ink-strong: rgba(22, 23, 26, 0.92);
  --ink-body: rgba(22, 23, 26, 0.72);
  background: linear-gradient(180deg, #f2eee8 0%, #ebe7e1 100%);
}

.auth-page::before {
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at 14% 10%, rgba(255, 255, 255, 0.68), transparent 36%), radial-gradient(circle at 74% 86%, rgba(41, 57, 79, 0.06), transparent 46%);
  content: '';
  pointer-events: none;
  animation: pageBreath 18s ease-in-out infinite;
}

.page-grain {
  background-image: radial-gradient(rgba(22, 22, 22, 0.12) 0.55px, transparent 0.55px);
  background-size: 20px 20px;
  opacity: 0.05;
}

.left-stage {
  overflow: visible;
  min-width: 0;
  height: 100%;
}

.left-viewport {
  position: relative;
  width: 100%;
  min-width: 0;
  overflow: hidden;
  -webkit-mask-image: linear-gradient(90deg, #000 0%, #000 84%, rgba(0, 0, 0, 0.82) 92%, transparent 100%);
  mask-image: linear-gradient(90deg, #000 0%, #000 84%, rgba(0, 0, 0, 0.82) 92%, transparent 100%);
}

.left-canvas {
  position: relative;
  width: 152%;
  max-width: 1380px;
  padding-right: 8%;
}

.left-canvas::after {
  content: none;
}

.system-kicker {
  font-size: 10px;
  letter-spacing: 0.22em;
  text-transform: uppercase;
  color: rgba(31, 48, 73, 0.52);
}

.hero-title {
  font-weight: 520;
  text-wrap: balance;
}

.hero-copy {
  text-wrap: balance;
  color: var(--ink-body);
}

.value-card {
  border: 1px solid rgba(20, 20, 20, 0.07);
  border-radius: 18px;
  background: linear-gradient(162deg, rgba(255, 255, 255, 0.78), rgba(255, 255, 255, 0.58));
  padding: 12px;
  box-shadow: 0 8px 22px rgba(20, 20, 20, 0.035);
}

.value-card-main {
  border-color: rgba(57, 66, 89, 0.16);
  background: linear-gradient(162deg, rgba(255, 255, 255, 0.86), rgba(255, 255, 255, 0.65)), radial-gradient(circle at 22% 10%, rgba(214, 194, 250, 0.2), transparent 52%);
  box-shadow: 0 12px 24px rgba(21, 25, 36, 0.07), inset 0 1px 0 rgba(255, 255, 255, 0.62);
}

.value-card-sub {
  opacity: 0.92;
}

.value-cards-fade {
  -webkit-mask-image: linear-gradient(90deg, #000 0%, #000 90%, rgba(0, 0, 0, 0.72) 96%, transparent 100%);
  mask-image: linear-gradient(90deg, #000 0%, #000 90%, rgba(0, 0, 0, 0.72) 96%, transparent 100%);
}

.value-label {
  font-size: 10px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: rgba(41, 57, 79, 0.48);
}

.value-title {
  margin-top: 6px;
  font-size: 0.94rem;
  font-weight: 600;
  color: var(--ink-strong);
}

.value-copy {
  margin-top: 6px;
  font-size: 0.78rem;
  line-height: 1.45;
  color: rgba(22, 23, 26, 0.58);
}

.flow-step {
  color: rgba(20, 20, 20, 0.62);
}

.flow-arrow {
  color: rgba(20, 20, 20, 0.38);
}

.trust-hint {
  letter-spacing: 0.01em;
}

.trust-dot {
  height: 7px;
  width: 7px;
  border-radius: 999px;
  background: rgba(49, 79, 122, 0.78);
  box-shadow: 0 0 0 4px rgba(49, 79, 122, 0.08);
}

.preview-wrap::before { content: none; }

.preview-wrap {
  width: min(700px, 88%);
  max-width: none;
  -webkit-mask-image: linear-gradient(90deg, #000 0%, #000 90%, rgba(0, 0, 0, 0.72) 96%, transparent 100%);
  mask-image: linear-gradient(90deg, #000 0%, #000 90%, rgba(0, 0, 0, 0.72) 96%, transparent 100%);
}

.workspace-preview {
  position: relative;
  overflow: hidden;
  width: 100%;
  border: 1px solid rgba(20, 20, 20, 0.09);
  background: linear-gradient(164deg, rgba(255, 255, 255, 0.92), rgba(250, 247, 242, 0.84)), radial-gradient(circle at 80% 0%, rgba(255, 255, 255, 0.72), transparent 44%);
  box-shadow: 0 22px 54px rgba(20, 20, 20, 0.1), inset 0 1px 0 rgba(255, 255, 255, 0.82);
  transition: border-color 380ms ease, box-shadow 380ms ease;
}

.workspace-preview::after {
  position: absolute;
  inset: -1px;
  border-radius: inherit;
  background: radial-gradient(circle at 92% 14%, rgba(176, 158, 213, 0.24), transparent 40%), radial-gradient(circle at 86% 32%, rgba(204, 190, 228, 0.18), transparent 46%);
  opacity: 0;
  transition: opacity 420ms ease;
  content: '';
  pointer-events: none;
}

.workspace-preview.assistant-connecting::after { opacity: 0.58; }
.workspace-preview.assistant-connected::after { opacity: 0.82; }

.workspace-preview.assistant-connecting {
  border-color: rgba(128, 116, 164, 0.28);
  box-shadow: 0 24px 56px rgba(20, 20, 20, 0.12), 0 0 0 1px rgba(174, 158, 205, 0.16), inset 0 1px 0 rgba(255, 255, 255, 0.84);
}

.workspace-preview.assistant-connected {
  border-color: rgba(139, 124, 176, 0.34);
  box-shadow: 0 24px 58px rgba(20, 20, 20, 0.12), 0 0 0 1px rgba(187, 169, 219, 0.18), inset 0 1px 0 rgba(255, 255, 255, 0.86);
}

.preview-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 14px; }
.preview-kicker { font-size: 10px; letter-spacing: 0.2em; text-transform: uppercase; color: rgba(41, 57, 79, 0.5); }
.preview-title { margin-top: 8px; font-size: 1.03rem; font-weight: 600; color: rgba(20, 20, 20, 0.88); }

.preview-status {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  border-radius: 999px;
  border: 1px solid rgba(20, 20, 20, 0.1);
  background: rgba(255, 255, 255, 0.82);
  padding: 6px 10px;
  font-size: 11px;
  color: rgba(20, 20, 20, 0.56);
  transition: border-color 320ms ease, box-shadow 320ms ease, color 320ms ease;
}

.workspace-preview.assistant-connected .preview-status,
.workspace-preview.assistant-connecting .preview-status {
  border-color: rgba(128, 112, 165, 0.32);
  color: rgba(49, 41, 77, 0.74);
  box-shadow: 0 0 0 1px rgba(192, 174, 224, 0.16);
}

.status-dot {
  height: 6px;
  width: 6px;
  border-radius: 999px;
  background: rgba(117, 100, 161, 0.86);
  box-shadow: 0 0 0 4px rgba(167, 145, 209, 0.14);
  animation: statusPulse 5.8s ease-in-out infinite;
}

.preview-panel { border-radius: 20px; border: 1px solid rgba(20, 20, 20, 0.09); background: rgba(255, 255, 255, 0.72); padding: 12px; }
.panel-title { font-size: 11px; letter-spacing: 0.14em; text-transform: uppercase; color: rgba(20, 20, 20, 0.44); }
.asset-row { display: flex; align-items: center; gap: 8px; font-size: 0.82rem; color: rgba(20, 20, 20, 0.64); }
.asset-dot { height: 6px; width: 6px; border-radius: 999px; background: rgba(63, 95, 143, 0.72); }
.status-chip { border-radius: 999px; border: 1px solid rgba(20, 20, 20, 0.1); background: rgba(63, 95, 143, 0.09); padding: 6px 10px; font-size: 0.74rem; color: rgba(31, 48, 73, 0.66); }
.chat-bubble { border-radius: 16px; padding: 10px 12px; font-size: 0.83rem; line-height: 1.48; }
.user-bubble { margin-left: auto; max-width: 84%; background: linear-gradient(140deg, var(--brand-700), #243d62); color: rgba(255, 255, 255, 0.92); }
.ai-bubble { max-width: 88%; border: 1px solid rgba(20, 20, 20, 0.1); background: rgba(255, 255, 255, 0.84); color: rgba(20, 20, 20, 0.72); }
.outline-card { border-radius: 14px; border: 1px solid rgba(20, 20, 20, 0.1); background: rgba(255, 255, 255, 0.82); padding: 10px; }
.outline-index { font-size: 10px; letter-spacing: 0.16em; text-transform: uppercase; color: rgba(41, 57, 79, 0.5); }
.outline-title { margin-top: 6px; font-size: 0.84rem; font-weight: 600; color: rgba(20, 20, 20, 0.84); }
.outline-meta { margin-top: 4px; font-size: 0.72rem; color: rgba(20, 20, 20, 0.54); }

.preview-foot { display: grid; grid-template-columns: minmax(0, 1fr) 124px; gap: 10px; }
.prompt-shell { border-radius: 14px; border: 1px solid rgba(20, 20, 20, 0.1); background: rgba(255, 255, 255, 0.84); padding: 10px 12px; font-size: 0.82rem; color: rgba(20, 20, 20, 0.52); }

.preview-action {
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  background: linear-gradient(180deg, #45526a 0%, #313a4a 100%);
  color: rgba(255, 255, 255, 0.94);
  font-size: 0.82rem;
  font-weight: 600;
  box-shadow: 0 7px 12px rgba(28, 38, 57, 0.2), inset 0 1px 0 rgba(236, 244, 255, 0.18);
  transition: transform 220ms ease, filter 220ms ease, box-shadow 220ms ease;
}

.preview-action:hover {
  transform: translateY(-1px);
  filter: brightness(1.05);
  box-shadow: 0 9px 14px rgba(28, 38, 57, 0.22), inset 0 1px 0 rgba(236, 244, 255, 0.22);
}

.assistant-float {
  position: absolute;
  width: 220px;
  height: 220px;
  z-index: 6;
  pointer-events: none;
}

.auth-orb-anchor {
  transform: translate(-50%, -50%);
}

.assistant-orb {
  position: absolute;
  left: 0;
  top: 0;
  display: grid;
  place-items: center;
  width: 220px;
  height: 220px;
  pointer-events: none;
  filter: drop-shadow(0 20px 28px rgba(26, 24, 39, 0.28));
  animation: orbFloat 6.4s ease-in-out infinite;
}

.orb-halo {
  position: absolute;
  inset: -40px;
  border-radius: 999px;
  background: radial-gradient(circle, rgba(154, 135, 193, 0.3) 0%, rgba(154, 135, 193, 0.1) 48%, transparent 74%), radial-gradient(circle at 35% 32%, rgba(249, 240, 255, 0.16), transparent 58%);
  filter: blur(14px);
  opacity: 0.66;
  animation: haloBreath 5.4s ease-in-out infinite;
}

.orb-body {
  position: relative;
  width: 170px;
  height: 170px;
  border-radius: 999px;
  border: 1px solid rgba(202, 192, 228, 0.38);
  background: radial-gradient(circle at 34% 20%, rgba(235, 222, 255, 0.2), transparent 50%), linear-gradient(165deg, #161720 0%, #0f0f16 56%, #222233 100%);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.06), inset 0 -16px 24px rgba(0, 0, 0, 0.3), 0 4px 18px rgba(27, 25, 44, 0.24);
  animation: orbBreath 5.6s ease-in-out infinite;
  overflow: hidden;
}

.orb-sheen { position: absolute; border-radius: 999px; pointer-events: none; }
.orb-sheen-top { top: 10px; left: 50%; width: 52px; height: 14px; background: linear-gradient(90deg, rgba(226, 211, 249, 0), rgba(226, 211, 249, 0.44), rgba(226, 211, 249, 0)); transform: translateX(-50%); filter: blur(2px); }
.orb-sheen-bottom { left: 50%; bottom: 11px; width: 42px; height: 10px; background: radial-gradient(ellipse, rgba(203, 186, 234, 0.32), transparent 72%); transform: translateX(-50%); filter: blur(1.6px); }

.orb-ring { position: absolute; left: 50%; top: 50%; border-radius: 999px; border: 1px solid rgba(191, 177, 224, 0.42); transform: translate(-50%, -50%); mix-blend-mode: screen; }
.orb-ring-a { width: 220px; height: 150px; animation: ringShiftA 24s linear infinite; }
.orb-ring-b { width: 198px; height: 132px; border-color: rgba(170, 156, 209, 0.3); animation: ringShiftB 18s linear infinite; }
.orb-ring-c { width: 178px; height: 118px; border-color: rgba(214, 196, 235, 0.24); animation: ringShiftC 28s linear infinite; }

.orb-star { position: absolute; border-radius: 10px; background: linear-gradient(150deg, #e1b7ff, #8c82ff); clip-path: polygon(50% 0, 63% 36%, 100% 50%, 63% 64%, 50% 100%, 37% 64%, 0 50%, 37% 36%); filter: drop-shadow(0 0 7px rgba(147, 155, 242, 0.3)); }
.orb-star-main { left: 50%; top: 50%; width: 46px; height: 46px; transform: translate(-50%, -50%); }
.orb-star-mini { right: 38px; top: 34px; width: 15px; height: 15px; opacity: 0.8; }
.orb-particle { position: absolute; border-radius: 999px; background: rgba(229, 210, 255, 0.84); box-shadow: 0 0 8px rgba(186, 164, 224, 0.46); }
.particle-a { left: 8px; top: 42px; width: 4px; height: 4px; animation: particleFloatA 8.6s ease-in-out infinite; }
.particle-b { right: 8px; bottom: 30px; width: 3px; height: 3px; animation: particleFloatB 9.8s ease-in-out infinite; }

.assistant-orb.assistant-connecting .orb-halo { opacity: 0.78; }
.assistant-orb.assistant-connected .orb-halo { opacity: 0.92; }
.assistant-orb.assistant-connecting .orb-ring { border-color: rgba(182, 163, 220, 0.6); }
.assistant-orb.assistant-connected .orb-ring { border-color: rgba(211, 194, 236, 0.7); }
.assistant-float.assistant-mode-register .orb-halo { opacity: 0.78; }
.assistant-float.assistant-mode-register .orb-ring-a { animation-duration: 18s; }
.assistant-float.assistant-mode-register .orb-ring-b { animation-duration: 14s; }
.assistant-float.assistant-mode-register .orb-ring-c { animation-duration: 20s; }
.assistant-float.assistant-mode-register .orb-star-main { filter: drop-shadow(0 0 10px rgba(190, 160, 250, 0.5)); }

.auth-zone {
  position: relative;
  display: flex;
  min-height: 0;
  align-items: center;
  justify-content: flex-end;
}

.auth-orbit {
  position: relative;
  width: min(100%, 660px);
  height: 100%;
  min-height: min(100%, 820px);
}

.auth-shell {
  position: relative;
  z-index: 2;
  display: flex;
  height: 100%;
  width: 100%;
  min-height: 0;
  flex-direction: column;
  align-items: flex-end;
  padding: 26px 0 10px;
}

.auth-header,
.segmented-shell,
.segmented-shell-mini,
.assist-row,
.auth-primary,
.secondary-area,
.policy-copy {
  width: min(460px, 100%);
}

.card-float { animation: cardFloat 12s ease-in-out infinite; }
.auth-header { min-height: 116px; }
.auth-mode-copy { text-wrap: balance; min-height: 48px; }
.auth-form { margin-top: 12px; display: flex; min-height: 0; flex: 1 1 auto; flex-direction: column; align-items: flex-end; width: 100%; }
.assist-row { margin-top: auto !important; min-height: 78px; padding-top: 12px; }

.login-method-slot {
  width: min(460px, 100%);
  min-height: 38px;
}

.login-method-switch {
  transition: opacity 220ms ease, transform 220ms ease;
}

.login-method-switch.is-hidden {
  opacity: 0;
  pointer-events: none;
  transform: translateY(-4px);
}

.orbit-form {
  position: relative;
}

.orbit-field-group {
  position: relative;
  width: 100%;
  height: 456px;
  margin-top: 16px;
  margin-bottom: 18px;
}

.orbit-field-track {
  position: relative;
  width: 100%;
  height: 100%;
  --collapse-x: 200px;
  --collapse-y: 228px;
  --collapse-w: 236px;
}

.orbit-field-row {
  position: absolute;
  left: var(--x);
  top: var(--y);
  width: var(--w);
  transform: translate3d(0, -50%, 0);
  transition: left 420ms cubic-bezier(0.22, 1, 0.36, 1), top 420ms cubic-bezier(0.22, 1, 0.36, 1), width 340ms cubic-bezier(0.22, 1, 0.36, 1), opacity 320ms cubic-bezier(0.22, 1, 0.36, 1), filter 320ms cubic-bezier(0.22, 1, 0.36, 1), transform 360ms cubic-bezier(0.22, 1, 0.36, 1);
  transition-delay: var(--delay, 0ms);
  will-change: left, top, width;
}

.orbit-field-row.slot-active {
  opacity: 1;
  filter: blur(0);
  transform: translate3d(0, -50%, 0) scale(1);
}

.orbit-field-row.slot-inactive {
  left: var(--collapse-x);
  top: var(--collapse-y);
  width: var(--collapse-w);
  opacity: 0;
  pointer-events: none;
  filter: blur(8px);
  transform: translate3d(0, -50%, 0) scale(0.96);
}

.orbit-field-track.phase-collapsing .orbit-field-row.slot-active {
  left: var(--collapse-x);
  top: var(--collapse-y);
  width: var(--collapse-w);
  opacity: 0;
  filter: blur(8px);
  transform: translate3d(0, -50%, 0) scale(0.95);
  transition-delay: calc((4 - var(--order)) * 26ms);
}

.orbit-field-track.phase-collapsing .orbit-field-row {
  pointer-events: none;
}

.orbit-field-track.phase-expanding .orbit-field-row.slot-active {
  transition-delay: var(--delay, 0ms);
}

.orbit-field-track.phase-collapsing-secondary .orbit-field-row.slot-active[data-key='email'] {
  opacity: 1;
  filter: blur(0);
  transform: translate3d(0, -50%, 0) scale(1);
}

.orbit-field-track.phase-collapsing-secondary .orbit-field-row.slot-active:not([data-key='email']) {
  left: var(--collapse-x);
  top: var(--collapse-y);
  width: var(--collapse-w);
  opacity: 0;
  filter: blur(8px);
  transform: translate3d(0, -50%, 0) scale(0.95);
}

.orbit-field-track.phase-collapsing-secondary .orbit-field-row.slot-active[data-key='email'] {
  transition-delay: 0ms;
}

.orbit-field-track.phase-expanding-secondary .orbit-field-row.slot-active[data-key='email'] {
  transition-delay: 0ms;
}

.orbit-field-track.phase-expanding-secondary .orbit-field-row.slot-active:not([data-key='email']) {
  transition-delay: var(--delay, 0ms);
}

.orbit-field-shell {
  height: 50px;
}

.segmented-shell {
  position: relative;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.42);
  background: rgba(255, 255, 255, 0.34);
  padding: 4px;
  backdrop-filter: blur(10px);
}

.segmented-slider {
  position: absolute;
  top: 4px;
  bottom: 4px;
  left: 0;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.8);
  box-shadow: 0 5px 14px rgba(20, 20, 20, 0.1), inset 0 1px 0 rgba(255, 255, 255, 0.9);
  transition: transform 420ms cubic-bezier(0.22, 1, 0.36, 1);
}

.segment-btn { position: relative; z-index: 1; height: 40px; border-radius: 10px; font-size: 0.92rem; font-weight: 500; transition: color 220ms ease; }

.segmented-shell-mini {
  width: min(272px, 100%);
  border-radius: 11px;
  border-color: rgba(255, 255, 255, 0.28);
  background: rgba(255, 255, 255, 0.2);
  padding: 3px;
}

.segment-btn-mini {
  height: 30px;
  font-size: 0.78rem;
  font-weight: 500;
}

.segment-btn:disabled {
  cursor: default;
  opacity: 0.56;
}

.field-shell {
  display: block;
  height: 100%;
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.56);
  background: rgba(255, 255, 255, 0.63);
  padding: 9px 13px;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.8), 0 1px 0 rgba(22, 24, 33, 0.02);
  transition: border-color 220ms ease, box-shadow 220ms ease, background-color 220ms ease, transform 220ms ease;
}

.field-shell:hover { border-color: rgba(48, 54, 72, 0.24); background: rgba(255, 255, 255, 0.68); }

.field-shell:focus-within {
  border-color: rgba(74, 70, 112, 0.46);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.86), 0 0 0 3px rgba(136, 125, 186, 0.15), 0 10px 20px rgba(18, 20, 28, 0.06);
  background: rgba(255, 255, 255, 0.78);
  transform: translateY(-0.5px);
}

.field-label { display: inline-block; font-size: 0.66rem; letter-spacing: 0.18em; text-transform: uppercase; color: rgba(20, 20, 20, 0.44); }
.field-input { margin-top: 5px; width: 100%; border: 0; background: transparent; color: rgba(20, 20, 20, 0.9); font-size: 0.94rem; line-height: 1.35; outline: 0; }
.field-input::placeholder { color: rgba(20, 20, 20, 0.34); }

.field-code-row {
  margin-top: 6px;
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  align-items: center;
  gap: 8px;
}

.field-input-code { margin-top: 0; }

.field-code-btn {
  position: relative;
  overflow: hidden;
  height: 34px;
  border-radius: 11px;
  border: 1px solid rgba(63, 95, 143, 0.18);
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.96) 0%, rgba(241, 245, 251, 0.9) 100%);
  padding: 0 12px;
  font-size: 0.76rem;
  font-weight: 600;
  letter-spacing: 0.012em;
  color: rgba(33, 49, 72, 0.8);
  white-space: nowrap;
  box-shadow: 0 8px 16px rgba(47, 67, 97, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.92);
  transition: transform 180ms ease, filter 180ms ease, box-shadow 180ms ease, opacity 180ms ease;
}

.field-code-btn::before {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.5), rgba(255, 255, 255, 0.12) 44%, transparent 82%);
  content: '';
  pointer-events: none;
}

.field-code-btn:hover {
  transform: translateY(-1px);
  filter: brightness(1.02);
  border-color: rgba(63, 95, 143, 0.28);
  color: rgba(31, 48, 73, 0.92);
  box-shadow: 0 10px 18px rgba(47, 67, 97, 0.12), inset 0 1px 0 rgba(255, 255, 255, 0.96);
}

.field-code-btn:disabled {
  opacity: 0.48;
  cursor: default;
  transform: none;
  border-color: rgba(63, 95, 143, 0.12);
  box-shadow: 0 5px 10px rgba(47, 67, 97, 0.05), inset 0 1px 0 rgba(255, 255, 255, 0.82);
}

.auth-primary {
  position: relative;
  overflow: hidden;
  display: inline-flex;
  margin-top: 8px;
  width: min(460px, 100%);
  align-self: flex-end;
  height: 53px;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 14px;
  background: linear-gradient(180deg, #3f4758 0%, #2f3645 100%);
  color: #ffffff;
  font-size: 0.95rem;
  font-weight: 600;
  letter-spacing: 0.012em;
  box-shadow: 0 8px 12px rgba(29, 37, 52, 0.2), 0 1px 4px rgba(29, 37, 52, 0.12), inset 0 1px 0 rgba(233, 240, 252, 0.15);
  transition: transform 220ms ease, filter 220ms ease, box-shadow 220ms ease;
}

.auth-primary::before {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.2), rgba(255, 255, 255, 0.06) 30%, transparent 62%);
  content: '';
  pointer-events: none;
}

.auth-primary:hover {
  transform: translateY(-1px);
  filter: brightness(1.05);
  box-shadow: 0 9px 13px rgba(29, 37, 52, 0.22), 0 2px 5px rgba(29, 37, 52, 0.14), inset 0 1px 0 rgba(242, 248, 255, 0.2);
}

.auth-primary:active { transform: translateY(0) scale(0.992); }

.secondary-btn {
  display: flex;
  width: 100%;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  background: rgba(255, 255, 255, 0.52);
  padding: 10px 12px;
  font-size: 0.86rem;
  font-weight: 500;
  color: rgba(20, 20, 20, 0.68);
  transition: border-color 220ms ease, color 220ms ease, transform 220ms ease;
}

.secondary-btn:hover { border-color: rgba(63, 95, 143, 0.34); color: rgba(31, 48, 73, 0.86); transform: translateY(-1px); }
.secondary-btn-soft { border-style: dashed; }
.policy-copy { margin-top: 14px; }

.head-fade-enter-active,
.head-fade-leave-active,
.assist-fade-enter-active,
.assist-fade-leave-active,
.hint-fade-enter-active,
.hint-fade-leave-active {
  transition: opacity 380ms cubic-bezier(0.22, 1, 0.36, 1), transform 400ms cubic-bezier(0.22, 1, 0.36, 1), filter 360ms cubic-bezier(0.22, 1, 0.36, 1);
}

.head-fade-enter-from,
.assist-fade-enter-from,
.hint-fade-enter-from {
  opacity: 0;
  transform: translateY(10px) scale(0.99);
  filter: blur(6px);
}

.head-fade-leave-to,
.assist-fade-leave-to,
.hint-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px) scale(0.99);
  filter: blur(6px);
}

@keyframes pageBreath { 0%, 100% { opacity: 0.92; } 50% { opacity: 1; } }
@keyframes cardFloat { 0%, 100% { transform: translate3d(0, 0, 0); } 50% { transform: translate3d(0, -3px, 0); } }
@keyframes statusPulse { 0%, 100% { opacity: 0.7; transform: scale(0.9); } 50% { opacity: 1; transform: scale(1.08); } }
@keyframes orbFloat { 0%, 100% { transform: translate3d(0, 0, 0); } 50% { transform: translate3d(0, -6px, 0); } }
@keyframes orbBreath { 0%, 100% { transform: scale(0.985); } 50% { transform: scale(1.02); } }
@keyframes haloBreath { 0%, 100% { opacity: 0.54; transform: scale(0.94); } 50% { opacity: 0.82; transform: scale(1.08); } }
@keyframes ringShiftA { 0% { transform: translate(-50%, -50%) rotate(10deg); } 100% { transform: translate(-50%, -50%) rotate(370deg); } }
@keyframes ringShiftB { 0% { transform: translate(-50%, -50%) rotate(-22deg); } 100% { transform: translate(-50%, -50%) rotate(338deg); } }
@keyframes ringShiftC { 0% { transform: translate(-50%, -50%) rotate(34deg); } 100% { transform: translate(-50%, -50%) rotate(-326deg); } }
@keyframes particleFloatA { 0%, 100% { opacity: 0.26; transform: translate3d(0, 0, 0); } 50% { opacity: 0.74; transform: translate3d(-4px, -6px, 0); } }
@keyframes particleFloatB { 0%, 100% { opacity: 0.3; transform: translate3d(0, 0, 0); } 50% { opacity: 0.68; transform: translate3d(4px, 5px, 0); } }

@media (max-height: 860px) and (min-width: 1024px) {
  .hero-title { font-size: 2.48rem !important; line-height: 1.08 !important; }
  .hero-copy { line-height: 1.58rem !important; }
  .value-card { padding: 10px; }
  .left-canvas { width: 148%; }
  .preview-wrap { margin-top: 6px; width: min(646px, 85%); }
  .workspace-preview { transform: scale(0.95); transform-origin: left top; }
  .auth-orbit { width: min(100%, 620px); }
  .auth-shell { padding-top: 14px; }
  .auth-header { min-height: 102px; }
  .login-method-slot { min-height: 36px; }
  .orbit-field-group { height: 434px; margin-top: 14px; margin-bottom: 18px; }
  .auth-orb-anchor { width: 186px; height: 186px; }
  .assistant-orb { width: 186px; height: 186px; }
  .orb-body { width: 142px; height: 142px; }
}

@media (max-width: 1023px) {
  .auth-zone {
    justify-content: center;
    align-items: flex-start;
  }

  .auth-orbit {
    width: 100%;
    min-height: auto;
  }

  .auth-shell {
    padding-top: 8px;
    align-items: stretch;
  }

  .auth-header,
  .segmented-shell,
  .segmented-shell-mini,
  .assist-row,
  .auth-primary,
  .secondary-area,
  .policy-copy {
    width: 100%;
  }

  .auth-orb-anchor {
    display: none;
  }

  .orbit-field-group {
    height: auto;
    margin-top: 10px;
  }

  .orbit-field-track {
    display: grid;
    gap: 14px;
    height: auto;
  }

  .orbit-field-row {
    position: static;
    width: 100% !important;
    transform: none;
  }

  .orbit-field-row.slot-inactive {
    display: none;
  }

  .login-method-slot {
    min-height: 0;
  }

  .orbit-field-shell {
    height: auto;
    min-height: 62px;
  }
}
</style>
