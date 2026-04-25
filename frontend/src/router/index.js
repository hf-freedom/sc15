import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'CreateOrder',
    component: () => import('../views/CreateOrder.vue')
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('../views/OrderList.vue')
  },
  {
    path: '/fee-calculate',
    name: 'FeeCalculate',
    component: () => import('../views/FeeCalculate.vue')
  },
  {
    path: '/trajectory',
    name: 'Trajectory',
    component: () => import('../views/Trajectory.vue')
  },
  {
    path: '/sites',
    name: 'SiteManagement',
    component: () => import('../views/SiteManagement.vue')
  },
  {
    path: '/couriers',
    name: 'CourierManagement',
    component: () => import('../views/CourierManagement.vue')
  },
  {
    path: '/packages',
    name: 'PackageManagement',
    component: () => import('../views/PackageManagement.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
