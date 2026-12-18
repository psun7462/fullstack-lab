import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    // 本地开发：浏览器请求 /api/* → Vite 转发给后端，浏览器看来是同源，无跨域问题
    proxy: { '/api': 'http://localhost:8080' },
  },
})
