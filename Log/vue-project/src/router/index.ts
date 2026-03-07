import { createRouter, createWebHistory } from 'vue-router'
import {getLocalStorage} from "@/utils/utils.ts";
import Constants from '@/utils/constants';

// 环境变量类型声明
interface ImportMeta {
  env: {
    BASE_URL: string
  }
}

// @ts-ignore
// @ts-ignore
const router = createRouter({
  // history: createWebHistory(import.meta.env.BASE_URL),
  history: createWebHistory((import.meta as any).env.BASE_URL),

  routes: [
    {
      path: '/',
      redirect: '/login'  // 将根路径重定向到登录页面
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue') // 登录页面组件
    },
    /*

        {
          path: '/welcome',
          name: 'Welcome',
          component: () => import('../views/Welcome.vue'),
        }, */
    {
      path: '/index',
      name: 'Index',
      component: () => import('../views/index.vue'),

      children: [
        {
          path: '/welcome',
          name: 'Welcome',
          component: () => import('../views/Welcome.vue'),  // 添加根路由
        },

        // 管理员路由
        {
          path : '/admin',
          name: 'Admin',
          component:() => import('../views/admin/List.vue')
        },
        {
          path: '/admin/security',
          name: 'AdminSecurity',
          component:()=> import('../views/admin/Security.vue')
        },
        {
          path: '/admin/log',
          name: 'AdminLog',
          component: () => import('../views/admin/Log.vue')
        },

        // 系统设置路由
        {
          path: '/system/basic',
          name: 'SystemBasic',
          component: () => import('../views/system/Basic.vue')
        },
        {
          path: '/system/backup',
          name: 'SystemBackup',
          component: () => import('../views/system/Backup.vue')
        },
        {
          path: '/system/log',
          name: 'SystemLog',
          component: () => import('../views/system/Log.vue')
        }
      ]
      // },
      // {
      //   path: '/about',
      //   name: 'about',
      //   // route level code-splitting
      //   // this generates a separate chunk (About.[hash].js) for this route
      //   // which is lazy-loaded when the route is visited.
      //   component: () => import('../views/Welcome.vue'),  // 修正为 Welcome.vue
    },
  ],
})


// 全局前置守卫

/*
router.beforeEach((to, from, next) => {
  // 检查是否是登录页面
  if (to.path === '/login') {
    next() // 如果是登录页面，直接放行
    return
  }
  // 检查本地存储中是否有token
  const token = getLocalStorage(Constants.TOKEN_STORAGE_KEY)

  if (token) {
    // 如果有token，允许访问
    next()
  } else {
    // 如果没有token，重定向到登录页面
    next('/login')
  }
})
*/

import { useUserStore } from '@/stores/userStore'

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  // 检查是否是登录页面
  if (to.path === '/login') {
    next() // 如果是登录页面，直接放行
    return
  }
  // 检查本地存储中是否有token
  const token = getLocalStorage(Constants.TOKEN_STORAGE_KEY)

  if (token) {
    // 如果有token，允许访问
    next()
  } else {
    // 如果没有token，重定向到登录页面
    next('/login')
  }
})


//   if (to.path === '/login') {
//     next(); return
//   }
//
//   if (userStore.isLoggedIn) {
//     next()
//   } else {
//     next('/login')
//   }
// })

export default router
