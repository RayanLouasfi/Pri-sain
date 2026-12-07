import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { creerDetenu, recupererDetenus } from '../api/detenus'

export function useDetenus() {
  return useQuery({ queryKey: ['detenus'], queryFn: recupererDetenus })
}

export function useCreerDetenu() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: creerDetenu,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['detenus'] }),
  })
}
