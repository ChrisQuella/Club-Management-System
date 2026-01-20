import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 8080,
    proxy: {
      '/association': {
        target: 'http://localhost:9211',
        changeOrigin: true
      }
    }
  }
})
