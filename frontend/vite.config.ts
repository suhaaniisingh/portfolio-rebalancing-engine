import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  test: {
    // A simulated browser DOM, so components can render without a real browser
    environment: 'jsdom',
    setupFiles: './src/test/setup.ts',
  },
})
