import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// En développement, Vite sert la CSR et transmet le reste à Spring Boot :
// le navigateur voit une seule origine, donc la session et le jeton CSRF fonctionnent.
const spring = 'http://localhost:8080'

export default defineConfig({
  base: '/app/',
  plugins: [react()],
  server: {
    port: 5173,
    proxy: Object.fromEntries(
      ['/api', '/login', '/logout', '/admin', '/enseignant'].map((chemin) => [chemin, spring]),
    ),
  },
})
