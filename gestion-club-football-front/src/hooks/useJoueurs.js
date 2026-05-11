// Hooks pour la ressource "joueurs".
//
// IMPORTANT : le backend renvoie une Page<JoueurResponseDTO> sur GET /api/joueurs.
// La reponse a la forme : { content: [...], totalElements, totalPages, number, size, ... }

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import apiClient from '../services/api'

// Cle "racine" partagee. On l'utilise dans les invalidations apres mutation.
// Toute query dont la queryKey commence par ['joueurs'] sera invalidee.
export const JOUEURS_QUERY_KEY = ['joueurs']

// ================== READ ==================

/**
 * useJoueurs : recupere une page de joueurs avec filtres + pagination + tri.
 *
 * On utilise GET /joueurs/search qui accepte TOUS les filtres et la pagination.
 * Sans filtres, ca renvoie simplement tous les joueurs pagines.
 *
 * @param {object} params
 * @param {string} params.nom        - filtre par nom (partiel ou complet)
 * @param {string} params.poste      - filtre par poste (enum)
 * @param {string} params.situation  - filtre par situation (enum)
 * @param {number} params.equipeId   - filtre par equipe
 * @param {number} params.page       - numero de page (0-indexed)
 * @param {number} params.size       - nb par page
 * @param {string} params.sortBy     - champ de tri
 * @param {string} params.sortDir    - 'asc' ou 'desc'
 */
export function useJoueurs({
  nom,
  poste,
  situation,
  equipeId,
  page = 0,
  size = 1000,
  sortBy = 'nom',
  sortDir = 'asc',
} = {}) {
  // Construit les params en EXCLUANT les filtres vides.
  // POURQUOI ? Si on envoie ?nom=&poste=, le backend peut interpreter ca comme "nom vide" au lieu de "pas de filtre".
  const params = { page, size, sortBy, sortDir }
  if (nom) params.nom = nom
  if (poste) params.poste = poste
  if (situation) params.situation = situation
  if (equipeId) params.equipeId = equipeId

  return useQuery({
    // queryKey : inclut TOUS les params -> chaque combinaison a son propre cache.
    // POURQUOI ? Si l'user change de filtre, on veut refetch ; si il revient au filtre precedent, on a le cache.
    queryKey: ['joueurs', params],
    queryFn: () =>
      apiClient
        .get('/joueurs/search', { params })
        .then((r) => r.data),
    // keepPreviousData : evite que la table flash a vide pendant qu'on change de page/filtre.
    // L'ancienne data reste affichee jusqu'a ce que la nouvelle arrive.
    placeholderData: (prev) => prev,
  })
}

/**
 * useJoueur : recupere UN joueur par son id.
 * Utilise dans le formulaire de modification.
 */
export function useJoueur(id) {
  return useQuery({
    queryKey: ['joueurs', id],
    queryFn: () => apiClient.get(`/joueurs/${id}`).then((r) => r.data),
    // enabled : la query ne s'execute que si id est defini.
    // POURQUOI ? Au montage, id peut etre undefined le temps que useParams se peuple.
    enabled: Boolean(id),
  })
}

// ================== WRITE ==================

/**
 * useCreateJoueur : POST /api/joueurs
 *
 * Usage :
 *   const create = useCreateJoueur()
 *   create.mutate({ nom: 'Diop', ... })
 *   // create.isPending : true pendant l'appel
 *   // create.isError, create.error
 *   // create.isSuccess
 */
export function useCreateJoueur() {
  // queryClient : permet d'invalider d'autres caches apres succes.
  const queryClient = useQueryClient()

  return useMutation({
    // mutationFn : recoit les variables passees a mutate() et fait l'appel HTTP.
    mutationFn: (joueurData) =>
      apiClient.post('/joueurs', joueurData).then((r) => r.data),

    // onSuccess : se declenche apres une mutation reussie.
    // Ici on invalide TOUTES les queries qui commencent par ['joueurs'],
    // pour que la liste se rafraichisse automatiquement.
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: JOUEURS_QUERY_KEY })
    },
  })
}

/**
 * useUpdateJoueur : PUT /api/joueurs/{id}
 *
 * Usage :
 *   const update = useUpdateJoueur()
 *   update.mutate({ id: 5, data: { nom: '...', ... } })
 */
export function useUpdateJoueur() {
  const queryClient = useQueryClient()

  return useMutation({
    // On recoit { id, data } et on construit la bonne URL.
    mutationFn: ({ id, data }) =>
      apiClient.put(`/joueurs/${id}`, data).then((r) => r.data),

    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: JOUEURS_QUERY_KEY })
    },
  })
}

/**
 * useDeleteJoueur : DELETE /api/joueurs/{id}
 *
 * Usage :
 *   const del = useDeleteJoueur()
 *   del.mutate(5)  // l'id directement
 */
export function useDeleteJoueur() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (id) => apiClient.delete(`/joueurs/${id}`),

    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: JOUEURS_QUERY_KEY })
    },
  })
}
