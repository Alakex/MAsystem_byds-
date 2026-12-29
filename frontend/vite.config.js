import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 3000,
    // 同时监听 IPv4/IPv6, 避免 localhost 解析到 ::1 时 127.0.0.1:3000 打不开(也便于同局域网设备访问)
    host: true,
    open: true,
    proxy: {
      '/api': {
        // 用 127.0.0.1 而非 localhost: Node 17+ 会优先把 localhost 解析为 IPv6, 易出现代理 ECONNREFUSED
        target: 'http://127.0.0.1:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})
