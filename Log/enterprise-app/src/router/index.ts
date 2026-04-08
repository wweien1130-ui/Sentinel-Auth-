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
          path: 'settings',
          name: 'Settings',
          component: () => import('../views/settings/Settings.vue')
        },
        {
          path: 'attendance-rule',
          name: 'AttendanceRule',
          component: () => import('../views/attendance/AttendanceRule.vue')
        },
        {
          path: 'salary-template',
          name: 'SalaryTemplate',
          component: () => import('../views/salary/SalaryTemplate.vue')
        },
        {
          path: 'employees',
          name: 'Employees',
          component: () => import('../views/employees/Employees.vue')
        },
        {
          path: 'departments',
          name: 'Departments',
          component: () => import('../views/departments/Departments.vue')
        }
      ]
    }
  ]
})

export default router
