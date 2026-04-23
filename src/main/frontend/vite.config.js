import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  // Use relative asset paths so app works under WildFly WAR context path.
  base: './',
  server: {
    port: 5173,
    // Khi dev: proxy /api sang Spring Boot
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      }
    }
  },
  build: {
    // Keep default dist/ so Maven copy step can package static assets correctly.
    outDir: 'dist',
    emptyOutDir: true,
  },
})