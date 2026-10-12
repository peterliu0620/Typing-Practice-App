import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 构建产物由网关（:8080）托管，使用相对路径 + hash 路由
export default defineConfig({
  base: './',
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: 'dist',
    chunkSizeWarningLimit: 1500
  }
})
