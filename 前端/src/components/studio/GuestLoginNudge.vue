<template>
  <Transition name="gate-fade">
    <div
      v-if="isGuestMode && loginNudgeVisible"
      class="fixed inset-0 z-[95] flex items-center justify-center bg-[rgba(19,24,31,0.38)] p-4 backdrop-blur-[10px]"
    >
      <section class="w-full max-w-[640px] rounded-[32px] border border-white/30 bg-[linear-gradient(180deg,rgba(255,255,255,0.98),rgba(245,243,238,0.96))] p-6 shadow-[0_32px_120px_rgba(10,14,20,0.26)] md:p-8">
        <div class="flex items-start justify-between gap-4">
          <div class="min-w-0">
            <div class="text-[11px] uppercase tracking-[0.24em] text-black/38">
              教师登录
            </div>
            <h2 class="mt-3 text-[1.8rem] font-semibold leading-[1.08] tracking-[-0.03em] text-black/90">
              未登录身份暂不能使用智能助手功能
            </h2>
            <p class="mt-3 max-w-[520px] text-[15px] leading-7 text-black/58">
              为了{{ lockReason }}，请先完成教师账号登录。当前工作台页面可以继续浏览，但聊天生成、课件预览和后续导出都需要登录后开启。
            </p>
          </div>

          <div class="shrink-0 rounded-full border border-black/10 bg-white/84 px-3 py-1.5 text-[11px] text-black/48">
            未登录
          </div>
        </div>

        <div class="mt-6 grid gap-3 md:grid-cols-3">
          <article class="rounded-[22px] border border-black/10 bg-white/80 p-4">
            <div class="text-[10px] uppercase tracking-[0.18em] text-black/34">
              当前状态
            </div>
            <div class="mt-2 text-base font-semibold text-black/86">
              智能助手入口已锁定
            </div>
            <div class="mt-2 text-sm leading-6 text-black/50">
              发送对话、快捷提示和预览按钮都会保持禁用状态。
            </div>
          </article>

          <article class="rounded-[22px] border border-black/10 bg-white/80 p-4">
            <div class="text-[10px] uppercase tracking-[0.18em] text-black/34">
              浏览模式
            </div>
            <div class="mt-2 text-base font-semibold text-black/86">
              可以继续浏览工作台
            </div>
            <div class="mt-2 text-sm leading-6 text-black/50">
              你仍然可以查看界面结构、模板区和当前课件布局。
            </div>
          </article>

          <article class="rounded-[22px] border border-black/10 bg-white/80 p-4">
            <div class="text-[10px] uppercase tracking-[0.18em] text-black/34">
              登录后继续
            </div>
            <div class="mt-2 text-base font-semibold text-black/86">
              登录后原位继续
            </div>
            <div class="mt-2 text-sm leading-6 text-black/50">
              登录成功会回到当前工作台，不需要重新进入页面。
            </div>
          </article>
        </div>

        <div class="mt-7 flex flex-col-reverse gap-3 sm:flex-row sm:justify-end">
          <button
            class="inline-flex items-center justify-center rounded-full border border-black/10 bg-white px-5 py-3 text-sm text-black/62 transition hover:bg-black hover:text-white"
            type="button"
            @click="session.hideLoginNudge()"
          >
            先浏览页面
          </button>
          <button
            class="inline-flex items-center justify-center rounded-full bg-black px-6 py-3 text-sm text-white shadow-[0_14px_40px_rgba(0,0,0,0.14)] transition hover:scale-[1.01] active:scale-[0.98]"
            type="button"
            @click="session.goToAuth()"
          >
            登录后继续
          </button>
        </div>
      </section>
    </div>
  </Transition>
</template>

<script setup lang="ts">
import { storeToRefs } from 'pinia';

import { useSessionStore } from '@/stores/session';

const session = useSessionStore();
const { isGuestMode, lockReason, loginNudgeVisible } = storeToRefs(session);
</script>

<style scoped>
.gate-fade-enter-active,
.gate-fade-leave-active {
  transition: opacity 220ms ease, transform 260ms ease;
}

.gate-fade-enter-from,
.gate-fade-leave-to {
  opacity: 0;
  transform: scale(0.985);
}
</style>
