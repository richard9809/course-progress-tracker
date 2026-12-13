import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// The backend serves everything under /api, so the dev proxy needs no rewrite and no CORS config.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
