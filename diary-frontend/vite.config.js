import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  // 路径别名，@ 指向 src
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  // 开发服务配置
  server: {
    port: 3000,
    open: true,
    // 开发环境代理，解决跨域（和后端地址对应）
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      },
      '/bc': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})