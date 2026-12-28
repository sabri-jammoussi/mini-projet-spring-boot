import { defineConfig } from 'vite';

// Une seule adresse pour toute l'application : l'API et les pages SSR de l'administration passent par le client.
// L'en-tête Host reste celui du navigateur, pour que les redirections de Spring gardent cette adresse.
const serveur = { target: 'http://localhost:8080', changeOrigin: false };

export default defineConfig({
  server: {
    port: 5173,
    strictPort: true,
    proxy: { '^/(api|admin|connexion|deconnexion|css)([/?]|$)': serveur },
  },
});
