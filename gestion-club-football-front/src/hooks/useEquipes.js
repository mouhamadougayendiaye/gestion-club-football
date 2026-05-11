// Hooks pour la ressource "equipes".
//
// Le backend GET /api/equipes renvoie un List<> (pas de pagination).
// On garde donc une signature simple : useEquipes() retourne directement le tableau.

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import apiClient from '../services/api'

export const EQUIPES_QUERY_KEY = ['equipes']

// ================== READ ==================

export function useEquipes() {
  return useQuery({
    queryKey: EQUIPES_QUERY_KEY,
    queryFn: () => apiClient.get('/equipes').then((r) => r.data),
  })
}

// ================== WRITE ==================

export function useCreateEquipe() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (data) => apiClient.post('/equipes', data).then((r) => r.data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: EQUIPES_QUERY_KEY })
      // On invalide aussi 'joueurs' : le dropdown equipe dans le form Joueur peut avoir change.
      queryClient.invalidateQueries({ queryKey: ['joueurs'] })
    },
  })
}

export function useUpdateEquipe() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, data }) =>
      apiClient.put(`/equipes/${id}`, data).then((r) => r.data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: EQUIPES_QUERY_KEY })
      queryClient.invalidateQueries({ queryKey: ['joueurs'] })
    },
  })
}

export function useDeleteEquipe() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id) => apiClient.delete(`/equipes/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: EQUIPES_QUERY_KEY })
      queryClient.invalidateQueries({ queryKey: ['joueurs'] })
    },
  })
}
