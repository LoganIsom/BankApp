import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: {
      // Any request starting with /api gets forwarded to Spring Boot.
      // This means your React code calls fetch('/api/customers') and Vite
      // silently forwards it to http://localhost:8080/api/customers.
      // No CORS issues, no hardcoded backend URL in your React code.
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      }
    }
  }
})
