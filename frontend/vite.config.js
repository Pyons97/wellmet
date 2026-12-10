import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// In sviluppo le chiamate a /api vengono inoltrate al backend Spring Boot sulla porta 8080,
// così browser e API condividono la stessa origine.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
