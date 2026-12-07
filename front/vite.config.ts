import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    // En local, /api est relayé vers le back comme le fera le reverse proxy.
    // PRISAIN_API permet de viser un autre port si 8080 est déjà pris sur le poste.
    proxy: { '/api': process.env.PRISAIN_API ?? 'http://localhost:8080' },
  },
  test: {
    include: ['src/**/*.test.ts'],
  },
})
