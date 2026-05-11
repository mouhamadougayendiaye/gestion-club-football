import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],

  // Le serveur de dev Vite tourne sur 5173.
  // On configure un proxy pour que les appels "/api/*" partent vers Spring Boot.
  server: {
    port: 5173,
    proxy: {
      // Toute requete commencant par "/api" sera redirigee vers le backend.
      '/api': {
        target: 'http://localhost:8081', // URL du Spring Boot
        changeOrigin: true,              // change l'entete Host pour que le backend accepte
        secure: false,                   // pas de HTTPS en local
      },
    },
  },
})
