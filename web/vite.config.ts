import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The Jeene backend is never modified by this project (no CORS middleware exists there),
// so every request goes through this dev proxy under /api. Point JEENE_API_TARGET at a
// local uvicorn or at the deployed Render URL.
const target = process.env.JEENE_API_TARGET ?? 'http://127.0.0.1:8000';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target,
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
});
