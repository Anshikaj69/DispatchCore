import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// DispatchCore frontend — Vite config.
// Dev server runs on port 3000 to match the TAD's Docker Compose port mapping.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    host: true
  },
  preview: {
    port: 3000,
    host: true
  }
})
