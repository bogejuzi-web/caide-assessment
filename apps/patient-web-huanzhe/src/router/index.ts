import { createRouter, createWebHashHistory } from 'vue-router'
import { caideRoutes } from '@/modules/assessment-caide/routes'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    // 首页重定向到 CAIDE 评测入口
    {
      path: '/',
      redirect: '/assessment/caide',
    },
    // CAIDE 评测模块路由
    ...caideRoutes,
  ],
})

export default router
