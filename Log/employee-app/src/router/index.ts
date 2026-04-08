import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue')
    },
    {
      path: '/home',
      name: 'Home',
      component: () => import('../views/Home.vue'),
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('../views/Dashboard.vue')
        },
        {
          path: 'attendance',
          name: 'Attendance',
          component: () => import('../views/attendance/Attendance.vue')
        },
        {
          path: 'leave',
          name: 'Leave',
          component: () => import('../views/leave/Leave.vue')
        },
        {
          path: 'salary',
          name: 'Salary',
          component: () => import('../views/salary/Salary.vue')
        },
        {
          path: 'profile',
          name: 'Profile',
          component: () => import('../views/profile/Profile.vue')
        }
      ]
    }
  ]
})

export default router
