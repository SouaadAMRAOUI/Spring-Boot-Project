import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Le proxy évite tout problème de CORS : le front appelle /api, Vite redirige vers Spring Boot.
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy: { '/api': 'http://localhost:8080' } },
});
