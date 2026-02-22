import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  server: {
    // 添加这个配置来控制浏览器打开行为
    // open: false, // 设置为false可以阻止自动打开浏览器
    // 或者保持自动打开但不强制聚焦
    // 额外检查：关闭可能的热更新强制焦点（如果有）


    hmr: {
      overlay: false, // 关闭热更新覆盖层（避免干扰）
    }


  }
})
