// RequireAdmin : helper qui n'affiche son contenu que si l'user a le role ADMIN.
//
// Usage typique : 
//   <RequireAdmin>
//     <Button onClick={handleDelete}>Supprimer</Button>
//   </RequireAdmin>
//
// Si pas admin -> ne rend rien (null). Pas d'erreur, juste invisible.
//
// POURQUOI ne pas faire {isAdmin && <Button .../>} dans chaque page ?
// On peut. Mais ce composant centralise la logique : si demain on change
// les regles de role (ex: un nouveau role MANAGER), on modifie ici uniquement.

import { useAuth } from '../../context/AuthContext'

export default function RequireAdmin({ children, fallback = null }) {
  const { isAdmin } = useAuth()

  // Si admin : on rend les enfants. Sinon : on rend le fallback (null par defaut).
  // POURQUOI un fallback optionnel ? Parfois on veut afficher un message a la place du bouton.
  return isAdmin ? children : fallback    
}
   