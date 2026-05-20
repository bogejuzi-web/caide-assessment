import type { RouteRecordRaw } from 'vue-router'

/**
 * CAIDE 评测模块路由配置
 * 使用懒加载（动态 import）
 */
export const caideRoutes: RouteRecordRaw[] = [
  {
    path: '/assessment/caide',
    name: 'CaideIntro',
    component: () => import('./IntroPage.vue'),
    meta: { title: 'CAIDE 痴呆风险评测' },
  },
  {
    path: '/assessment/caide/form',
    name: 'CaideForm',
    component: () => import('./FormPage.vue'),
    meta: { title: '评测问卷' },
  },
  {
    path: '/assessment/caide/result/:assessmentNo',
    name: 'CaideResult',
    component: () => import('./ResultPage.vue'),
    meta: { title: '评测结果' },
  },
  {
    path: '/assessment/caide/history',
    name: 'CaideHistory',
    component: () => import('./HistoryPage.vue'),
    meta: { title: '评测历史' },
  },
  {
    path: '/assessment/caide/detail/:assessmentNo',
    name: 'CaideDetail',
    component: () => import('./DetailPage.vue'),
    meta: { title: '评测详情' },
  },
]
