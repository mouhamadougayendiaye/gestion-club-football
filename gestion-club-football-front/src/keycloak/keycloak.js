// Configuration Keycloak pour l'application "Gestion Club Football".
//
// On importe la classe Keycloak fournie par le SDK officiel.
import Keycloak from 'keycloak-js'

// On cree UNE SEULE instance partagee par toute l'app.
// POURQUOI une seule ? Parce qu'elle contient le token, l'utilisateur, etc.
// Si on en creait plusieurs, on aurait des etats incoherents.
const keycloak = new Keycloak({
  // URL du serveur Keycloak (port 8080, defini dans docker-compose).
  url: 'http://localhost:8080',

  // Le "realm" = espace de noms / royaume Keycloak qui contient nos utilisateurs.
  realm: 'club-football',

  // L'identifiant client public (cote frontend).
  // POURQUOI pas le client_secret ici ? Parce qu'il est stocke dans le navigateur :
  // n'importe qui peut le lire. Donc on utilise le flow "Authorization Code + PKCE",
  // qui ne necessite PAS de secret cote front (Keycloak le sait via la conf du realm).
  clientId: 'gestion-club-football',
})

export default keycloak
