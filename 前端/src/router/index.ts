import { createRouter, createWebHistory } from 'vue-router';

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior(_to, _from, savedPosition) {
    return savedPosition ?? { top: 0 };
  },
  routes: [
    {
      path: '/',
      name: 'studio',
      alias: '/studio',
      component: () => import('@/views/StudioView.vue'),
      meta: {
        title: '智能课件工作台 | 课件工作台',
      },
    },
    {
      path: '/auth',
      name: 'auth',
      component: () => import('@/views/HomeView.vue'),
      meta: {
        title: '智能课件工作台 | 认证登录',
      },
    },
    {
      path: '/templates',
      name: 'templates',
      component: () => import('@/views/TemplatesView.vue'),
      meta: {
        title: '智能课件工作台 | 模板中心',
      },
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('@/views/ProfileView.vue'),
      meta: {
        title: '智能课件工作台 | 个人信息',
      },
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/',
    },
  ],
});

router.afterEach((to) => {
  document.title = (to.meta.title as string) ?? '智能课件工作台';
});

export default router;
