import { createRouter, createWebHistory } from 'vue-router'
import {
  DataAnalysis,
  User,
  Box,
  Download,
  Upload,
  OfficeBuilding,
  PieChart
} from '@element-plus/icons-vue'
import Layout from '../layout/Layout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页', icon: DataAnalysis }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('../views/User.vue'),
        meta: { title: '用户管理', icon: User }
      },
      {
        path: 'goods',
        name: 'Goods',
        component: () => import('../views/Goods.vue'),
        meta: { title: '商品库存', icon: Box }
      },
      {
        path: 'inbound',
        name: 'Inbound',
        component: () => import('../views/Inbound.vue'),
        meta: { title: '入库管理', icon: Download }
      },
      {
        path: 'outbound',
        name: 'Outbound',
        component: () => import('../views/Outbound.vue'),
        meta: { title: '出库管理', icon: Upload }
      },
      {
        path: 'warehouse',
        name: 'Warehouse',
        component: () => import('../views/Warehouse.vue'),
        meta: { title: '仓库管理', icon: OfficeBuilding }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('../views/Statistics.vue'),
        meta: { title: '数据统计', icon: PieChart }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
    return
  }
  if (to.path === '/login' && token) {
    next('/dashboard')
    return
  }
  next()
})

export default router
