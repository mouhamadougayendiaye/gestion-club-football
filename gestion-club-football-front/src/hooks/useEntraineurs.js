// Hook simple pour recuperer la liste des entraineurs.
// Utilise dans le dropdown du formulaire Match.
//
// Pas de mutations ici : on ne CRUD pas les entraineurs depuis cette interface.
// Si un jour on en a besoin, on ajoutera useCreateEntraineur, etc.

import { useQuery } from '@tanstack/react-query'
import apiClient from '../services/api'

export const ENTRAINEURS_QUERY_KEY = ['entraineurs']

export function useEntraineurs() {
  return useQuery({
    queryKey: ENTRAINEURS_QUERY_KEY,
    queryFn: () => apiClient.get('/entraineurs').then((r) => r.data),
  })
}
