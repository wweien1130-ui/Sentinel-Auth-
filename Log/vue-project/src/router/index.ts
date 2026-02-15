import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    //  {
    //   path: '/',
    //   name: 'Home',
    //   redirect: '/welcome'  // 将根路径重定向到 welcome 页面
    // },
/* 

    {
      path: '/welcome',
      name: 'Welcome',
      component: () => import('../views/Welcome.vue'),  // 添加根路由
    }, */
    {
    path: '/index',
    name: 'Index',
    component: () => import('../views/index.vue'),  // 添加根路由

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