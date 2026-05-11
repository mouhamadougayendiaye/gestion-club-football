// Client Axios centralise pour TOUS les appels au backend.
//
// POURQUOI un fichier dedie ?
// - Une seule URL de base, une seule config, un seul interceptor.
// - Si on change l'API demain, on modifie ICI et nulle part ailleurs.

import axios from 'axios'
import keycloak from '../keycloak/keycloak'

// 1) Creation de l'instance Axios.
//    baseURL: '/api' -> grace au proxy Vite (etape 2), cela ira vers http://localhost:8081/api
//    POURQUOI un baseURL relatif ? Pour eviter d'ecrire 'http://localhost:8081' en dur dans chaque appel.
const apiClient = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json',
  },
})

// 2) INTERCEPTOR DE REQUETE
//    S'execute AVANT chaque requete sortante. On ajoute le token JWT dans l'entete.
apiClient.interceptors.request.use(
  async (config) => {
    // Si l'utilisateur est connecte, on tente de rafraichir le token au besoin.
    // updateToken(30) : "rafraichis si expire dans moins de 30 secondes".
    // Cela evite d'envoyer un token expire au backend.
    if (keycloak.authenticated) {
      try {
        await keycloak.updateToken(30)
      } catch (err) {
        // Le refresh a echoue (token totalement expire) -> on deconnecte.
        console.error('Token refresh failed', err)
        keycloak.logout()
        return Promise.reject(err)
      }

      // On ajoute le token dans l'entete Authorization.
      // POURQUOI 'Bearer ...' ? C'est la convention OAuth2 (RFC 6750).
      // Spring Security s'attend a recevoir exactement ce format.
      config.headers.Authorization = `Bearer ${keycloak.token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 3) INTERCEPTOR DE REPONSE
//    S'execute apres chaque reponse. On gere les erreurs courantes ici.
apiClient.interceptors.response.use(
  // Cas succes : on laisse passer la reponse telle quelle.
  (response) => response,

  // Cas erreur : on regarde le code HTTP.
  (error) => {
    // 401 = pas authentifie / token invalide -> on force un nouveau login.
    if (error.response?.status === 401) {
      keycloak.login()
    }
    // 403 = authentifie mais pas le bon role -> on log, le composant gere l'affichage.
    if (error.response?.status === 403) {
      console.warn('Acces refuse : role insuffisant pour cette ressource')
    }
    // Toutes les autres erreurs sont propagees pour que le composant decide quoi faire.
    return Promise.reject(error)
  }
)

export default apiClient
