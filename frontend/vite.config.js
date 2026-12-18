import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// In sviluppo le chiamate a /api vengono inoltrate al backend Spring Boot sulla porta 8080,
// così browser e API condividono la stessa origine.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // Per il browser la chiamata è già della stessa origine: senza l'intestazione Origin
        // il backend non la tratta come richiesta CORS, anche quando l'app è aperta da un
        // altro dispositivo della rete (ad esempio uno smartphone, avviando il frontend con npx vite --host).
        configure: (proxy) => {
          proxy.on('proxyReq', (richiesta) => richiesta.removeHeader('origin'))
        },
      },
    },
  },
})
