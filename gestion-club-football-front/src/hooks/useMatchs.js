// Hooks pour la ressource "matchs".
//
// Le backend GET /api/matchs renvoie un List<>.
// On utilise GET /api/matchs/search (qui est pagine) pour la liste filtrable.

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import apiClient from '../services/api'

export const MATCHS_QUERY_KEY = ['matchs']

// ================== READ ==================

/**
 * useMatchs : version "tout" (sans pagination, pas de filtres).
 * Utilisee dans le dashboard pour le compteur.
 */
export function useMatchs() {
  return useQuery({
    queryKey: MATCHS_QUERY_KEY,
    queryFn: () => apiClient.get('/matchs').then((r) => r.data),
  })
}

/**
 * useMatchsPasses : matchs deja joues (utilise dans le dashboard).
 */
export function useMatchsPasses() {
  return useQuery({
    queryKey: ['matchs', 'passes'],
    queryFn: () => apiClient.get('/matchs/passes').then((r) => r.data),
  })
}

/**
 * useMatchsSearch : version paginee + filtrable pour la page Matchs.
 * Endpoint /search renvoie une Page<>.
 */
export function useMatchsSearch({
  statut,
  typeMatch,
  lieu,
  dateMatch,
  page = 0,
  size = 10,
  sortBy = 'dateMatch',
  sortDir = 'desc', // matchs les plus recents d'abord par defaut
} = {}) {
  const params = { page, size, sortBy, sortDir }
  if (statut) params.statut = statut
  if (typeMatch) params.typeMatch = typeMatch
  if (lieu) params.lieu = lieu
  if (dateMatch) params.dateMatch = dateMatch

  return useQuery({
    queryKey: ['matchs', 'search', params],
    queryFn: () => apiClient.get('/matchs/search', { params }).then((r) => r.data),
    placeholderData: (prev) => prev,
  })
}

// ================== WRITE ==================

export function useCreateMatch() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (data) => apiClient.post('/matchs', data).then((r) => r.data),
    onSuccess: () => {
      // Invalide TOUTES les queries 'matchs' (search, passes, simple).
      queryClient.invalidateQueries({ queryKey: MATCHS_QUERY_KEY })
    },
  })
}

export function useUpdateMatch() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, data }) =>
      apiClient.put(`/matchs/${id}`, data).then((r) => r.data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: MATCHS_QUERY_KEY })
    },
  })
}

export function useDeleteMatch() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id) => apiClient.delete(`/matchs/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: MATCHS_QUERY_KEY })
    },
  })
}

/**
 * useChangeMatchStatut : PATCH /matchs/{id}/statut?statut=XXX
 * (utilise en 9.2.2 - separe car c'est une action specifique).
 */
export function useChangeMatchStatut() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, statut }) =>
      apiClient
        .patch(`/matchs/${id}/statut`, null, { params: { statut } })
        .then((r) => r.data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: MATCHS_QUERY_KEY })
    },
  })
}
