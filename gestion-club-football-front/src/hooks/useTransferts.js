// Hooks pour la ressource "transferts".
//
// On utilise GET /api/transferts/search (pagine + filtre) pour la liste.

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import apiClient from '../services/api'

export const TRANSFERTS_QUERY_KEY = ['transferts']

// ================== READ ==================

/**
 * useTransfertsSearch : version paginee + filtrable.
 */
export function useTransfertsSearch({
  type,
  clubDestination,
  dateDebut,
  dateFin,
  joueurId,
  page = 0,
  size = 10,
  sortBy = 'dateTransfert',
  sortDir = 'desc',
} = {}) {
  const params = { page, size, sortBy, sortDir }
  if (type) params.type = type
  if (clubDestination) params.clubDestination = clubDestination
  if (dateDebut) params.dateDebut = dateDebut
  if (dateFin) params.dateFin = dateFin
  if (joueurId) params.joueurId = joueurId

  return useQuery({
    queryKey: ['transferts', 'search', params],
    queryFn: () =>
      apiClient.get('/transferts/search', { params }).then((r) => r.data),
    placeholderData: (prev) => prev,
  })
}

// ================== WRITE ==================

export function useCreateTransfert() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (data) => apiClient.post('/transferts', data).then((r) => r.data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: TRANSFERTS_QUERY_KEY })
      // Le transfert peut changer la situation du joueur -> on rafraichit aussi.
      queryClient.invalidateQueries({ queryKey: ['joueurs'] })
    },
  })
}

export function useUpdateTransfert() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, data }) =>
      apiClient.put(`/transferts/${id}`, data).then((r) => r.data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: TRANSFERTS_QUERY_KEY })
      queryClient.invalidateQueries({ queryKey: ['joueurs'] })
    },
  })
}

export function useDeleteTransfert() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (id) => apiClient.delete(`/transferts/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: TRANSFERTS_QUERY_KEY })
      queryClient.invalidateQueries({ queryKey: ['joueurs'] })
    },
  })
}
