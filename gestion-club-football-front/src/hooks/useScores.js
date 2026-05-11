// Hooks pour la ressource "scores".
//
// Le score est cree/modifie/supprime via /api/scores, mais on l'AFFICHE via
// les matchs (MatchResponseDTO.score). Donc apres mutation, on invalide ['matchs'].
// Pas de useQuery ici : on lit le score depuis la liste des matchs.

import { useMutation, useQueryClient } from '@tanstack/react-query'
import apiClient from '../services/api'

import { MATCHS_QUERY_KEY } from './useMatchs'

export function useCreateScore() {
  const queryClient = useQueryClient()
  return useMutation({
    // data = { butsDomicile, butsVisiteur, matchId }
    mutationFn: (data) => apiClient.post('/scores', data).then((r) => r.data),
    onSuccess: () => {
      // On rafraichit la liste des matchs pour que le nouveau score apparaisse.
      queryClient.invalidateQueries({ queryKey: MATCHS_QUERY_KEY })
    },
  })
}

export function useUpdateScore() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, data }) =>
      apiClient.put(`/scores/${id}`, data).then((r) => r.data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: MATCHS_QUERY_KEY })
    },
  })
}

export function useDeleteScore() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id) => apiClient.delete(`/scores/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: MATCHS_QUERY_KEY })
    },
  })
}
