// Contexte d'authentification : partage l'etat Keycloak avec toute l'app.
//
// POURQUOI un contexte ?
// Parce que beaucoup de composants ont besoin de savoir :
//   - qui est connecte (user)
//   - quel role il a (admin / user) -> pour afficher ou cacher les boutons
//   - le token (pour les appels API)
// Sans contexte, il faudrait passer ces infos en props a chaque composant : enfer.

import { createContext, useContext, useEffect, useState } from 'react'
import keycloak from '../keycloak/keycloak'

// 1) On cree le "tunnel" Context. La valeur par defaut (null) sera remplacee par <AuthProvider>.
const AuthContext = createContext(null)

// 2) Variable module-level : evite de re-initialiser Keycloak en mode StrictMode (double mount en dev).
//    React 18+ en dev appelle deux fois useEffect : sans ce flag, keycloak.init() planterait au 2eme appel.
let keycloakInitStarted = false

/**
 * AuthProvider : composant qui ENVELOPPE l'app.
 * Il fait l'init de Keycloak au montage et expose les infos via le Context.
 */
export function AuthProvider({ children }) {
  // authenticated = true si l'utilisateur est connecte. null = on ne sait pas encore (init en cours).
  const [authenticated, setAuthenticated] = useState(null)

  // L'effet qui declenche l'initialisation de Keycloak, une seule fois.
  useEffect(() => {
    // Garde-fou contre le double-init de React StrictMode.
    if (keycloakInitStarted) return
    keycloakInitStarted = true

    keycloak
      .init({
        // 'check-sso' : on ne force PAS le login. L'app se charge meme si non connecte.
        // POURQUOI ? Parce qu'on veut afficher une page "Login" plutot que rediriger brutalement.
        // (Alternative : 'login-required' redirige direct vers Keycloak.)
        onLoad: 'check-sso',

        // PKCE = "Proof Key for Code Exchange". Securise le flow OAuth2 pour les SPA.
        // Sans secret cote client, PKCE empeche l'interception du code d'autorisation.
        pkceMethod: 'S256',

        // Si on est deja connecte (cookie SSO valide chez Keycloak),
        // on rafraichit l'etat sans recharger la page.
        checkLoginIframe: false, // desactive : evite des erreurs CORS en dev
      })
      .then((isAuthenticated) => {
        // Le promise resolve avec true/false : connecte ou non.
        setAuthenticated(isAuthenticated)
      })
      .catch((err) => {
        // Si Keycloak est down, on log et on considere l'user comme non-connecte.
        console.error('Keycloak init error:', err)
        setAuthenticated(false)
      })

    // Auto-refresh du token : keycloak-js declenche cet evenement quand le token expire.
    // On lui dit : "rafraichis si plus que 30s a vivre".
    keycloak.onTokenExpired = () => {
      keycloak.updateToken(30).catch(() => {
        // Si le refresh echoue, on deconnecte l'utilisateur.
        keycloak.logout()
      })
    }
  }, [])

  // Tant que Keycloak n'a pas repondu, on affiche un message simple.
  // POURQUOI ? Pour eviter le "flash" : afficher la page Login pendant 200ms puis basculer sur Dashboard.
  if (authenticated === null) {
    return <div style={{ padding: 20 }}>Chargement de l'authentification...</div>
  }

  // Recuperation des roles depuis le token JWT.
  // Keycloak met les roles dans realm_access.roles (tableau de strings).
  // Optional chaining (?.) : si tokenParsed est undefined, on retourne tableau vide.
  const roles = keycloak.tokenParsed?.realm_access?.roles ?? []

  // Helpers pour tester un role rapidement dans les composants.
  // POURQUOI : ecrire isAdmin est plus lisible que roles.includes('ADMIN').
  const isAdmin = roles.includes('ADMIN')
  const isUser = roles.includes('USER')

  // L'objet "value" contient TOUT ce qu'on veut exposer a l'app.
  const value = {
    keycloak,                                    // instance brute (rarement utilisee directement)
    authenticated,                               // boolean
    username: keycloak.tokenParsed?.preferred_username, // ex: "admin-club"
    roles,                                       // tableau de roles
    isAdmin,                                     // helper booleen
    isUser,                                      // helper booleen
    login: () => keycloak.login(),               // declenche la redirection vers Keycloak
    logout: () => keycloak.logout(),             // deconnecte + redirige vers Keycloak
    // Fonction utilitaire : retourne le token actuel (utile pour axios).
    getToken: () => keycloak.token,
  }

  // <AuthContext.Provider value=...> rend "value" accessible a tous les enfants via useAuth().
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

/**
 * Hook custom useAuth() : raccourci pour consommer le contexte.
 * POURQUOI : au lieu d'ecrire `useContext(AuthContext)` partout, on ecrit `useAuth()`.
 */
export function useAuth() {
  const ctx = useContext(AuthContext)
  if (ctx === null) {
    // Garde-fou : si on appelle useAuth() en dehors du Provider, on lance une erreur claire.
    throw new Error('useAuth() doit etre utilise a l\'interieur de <AuthProvider>')
  }
  return ctx
}
