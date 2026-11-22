import { computed, ref } from 'vue';
import { defineStore } from 'pinia';

import { getMe, login as loginApi, register as registerApi, type UserSummary } from '@/api/backend';
import { getAuthToken, setAuthToken } from '@/api/client';
import router from '@/router';

export const useSessionStore = defineStore('session', () => {
  const currentUser = ref<UserSummary | null>(null);
  const profileCompletion = ref(0);
  const isAuthenticated = ref(Boolean(getAuthToken()));
  const isAiLocked = ref(false);
  const isRestoring = ref(false);
  const authError = ref('');
  const loginNudgeVisible = ref(false);
  const lockReason = ref('使用智能助手功能');
  const pendingRedirect = ref('/');

  const isGuestMode = computed(() => !isAuthenticated.value);

  function applyAuthenticatedUser(user: UserSummary, completion = profileCompletion.value) {
    currentUser.value = user;
    profileCompletion.value = completion;
    isAuthenticated.value = true;
    isAiLocked.value = false;
    loginNudgeVisible.value = false;
    authError.value = '';
  }

  function hideLoginNudge() {
    loginNudgeVisible.value = false;
  }

  function showLoginNudge(reason = lockReason.value, redirect = pendingRedirect.value) {
    if (isAuthenticated.value) {
      return;
    }

    lockReason.value = reason;
    pendingRedirect.value = redirect;
    loginNudgeVisible.value = true;
  }

  function lockGuestAccess(reason: string, redirect = '/') {
    if (isAuthenticated.value) {
      return;
    }

    isAiLocked.value = true;
    showLoginNudge(reason, redirect);
  }

  function markAuthenticated(user?: UserSummary) {
    applyAuthenticatedUser(user ?? currentUser.value ?? { id: 0, name: '刘昊洋', email: 'demo@school.edu.cn' });
  }

  async function login(email: string, password: string) {
    authError.value = '';
    const response = await loginApi(email, password);
    setAuthToken(response.token);
    applyAuthenticatedUser(response.user);
    return response.user;
  }

  async function register(payload: { name: string; email: string; password: string; emailCode?: string }) {
    authError.value = '';
    const response = await registerApi(payload);
    setAuthToken(response.token);
    applyAuthenticatedUser(response.user);
    return response.user;
  }

  async function restoreSession() {
    if (!getAuthToken() || currentUser.value || isRestoring.value) {
      return;
    }

    isRestoring.value = true;
    try {
      const me = await getMe();
      applyAuthenticatedUser(
        {
          id: me.id,
          name: me.name,
          email: me.email,
        },
        me.profileCompletion,
      );
    } catch {
      logout();
    } finally {
      isRestoring.value = false;
    }
  }

  function logout() {
    setAuthToken('');
    currentUser.value = null;
    profileCompletion.value = 0;
    isAuthenticated.value = false;
    isAiLocked.value = false;
    loginNudgeVisible.value = false;
  }

  async function goToAuth(reason = lockReason.value, redirect = pendingRedirect.value) {
    loginNudgeVisible.value = false;

    await router.push({
      name: 'auth',
      query: {
        redirect,
        reason,
      },
    });
  }

  function allowGuestConversation() {
    if (isAuthenticated.value) {
      return true;
    }

    lockGuestAccess('继续和智能助手共创课件', '/');
    return false;
  }

  function requireLogin(reason: string, redirect = '/') {
    if (isAuthenticated.value) {
      return true;
    }

    lockGuestAccess(reason, redirect);
    return false;
  }

  return {
    authError,
    currentUser,
    isAiLocked,
    isAuthenticated,
    isGuestMode,
    isRestoring,
    lockReason,
    loginNudgeVisible,
    profileCompletion,
    allowGuestConversation,
    goToAuth,
    hideLoginNudge,
    lockGuestAccess,
    login,
    logout,
    markAuthenticated,
    register,
    requireLogin,
    restoreSession,
    showLoginNudge,
  };
});
