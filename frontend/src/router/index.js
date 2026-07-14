import { createRouter, createWebHistory } from 'vue-router'
import { finishRouteLoading, startRouteLoading } from '@/utils/routeLoading'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/index', component: () => import('../views/Index.vue') },
  { path: '/announcements', component: () => import('../views/Announcements.vue') },
  { path: '/form', component: () => import('../views/Form.vue') },
  { path: '/ai', component: () => import('../views/AiAssistant.vue') },
  { path: '/mail', component: () => import('../views/Mail.vue') },
  { path: '/map', component: () => import('../views/CampusMap.vue') },
  { path: '/record', component: () => import('../views/Record.vue') },
  { path: '/contact', component: () => import('../views/Contact.vue') },
  { path: '/more', component: () => import('../views/More.vue') },
  { path: '/contactDetail', component: () => import('../views/ContactDetail.vue') },
  { path: '/mine', component: () => import('../views/Mine.vue') },
  { path: '/admin', component: () => import('../views/Admin.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  startRouteLoading()
  const token = sessionStorage.getItem('token') || localStorage.getItem('token')
  const role = sessionStorage.getItem('role') || localStorage.getItem('role')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.path.startsWith('/admin') && role !== 'ADMIN') {
    next('/index')
  } else if (to.path === '/login' && token) {
    next(role === 'ADMIN' ? '/admin' : '/index')
  } else {
    next()
  }
})

router.afterEach(() => {
  finishRouteLoading()
})

router.onError(() => {
  finishRouteLoading()
})

export default router
