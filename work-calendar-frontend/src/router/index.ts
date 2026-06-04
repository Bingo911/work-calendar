import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/CalendarView.vue')
  },
  {
    path: '/calendar',
    name: 'Calendar',
    component: () => import('@/views/CalendarView.vue')
  },
  {
    path: '/holiday-parse',
    name: 'HolidayParse',
    component: () => import('@/views/HolidayParseView.vue')
  },
  {
    path: '/holiday-day',
    name: 'HolidayDay',
    component: () => import('@/views/HolidayDayView.vue')
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

export default router
