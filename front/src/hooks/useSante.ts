import { useQuery } from '@tanstack/react-query'
import { recupererSante } from '../api/sante'

export function useSante() {
  return useQuery({ queryKey: ['sante'], queryFn: recupererSante, refetchInterval: 10_000 })
}
