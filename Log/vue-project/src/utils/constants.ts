/**
 * 常量 配置类
 * @Author: 潘多码
 * @Date: 2024-06-06 21:46:03
 * @公众号：潘多码
 * @Copyright 潘多码（ http://www.panduoma.com ）
 */

// 环境变量类型声明
interface ImportMeta {
  env: {
    VITE_APP_API_URL: string
  }
}

export default {
  // USER_TOKEN: 'pdmtoken',
  TOKEN_STORAGE_KEY: 'satoken', // 新增：token存储键名
  BASE_URL: (import.meta as any).env.VITE_APP_API_URL,//环境变量
  PAGE_SIZE: 10,//分页大小
  PAGE_ADMIN_LOGIN: '/login'//登录接口
}
