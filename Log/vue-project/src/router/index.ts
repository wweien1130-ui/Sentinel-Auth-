import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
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
        {
          path : '/admin',
          name: 'Admin',
          component:() => import('../views/admin/List.vue')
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

export default router
