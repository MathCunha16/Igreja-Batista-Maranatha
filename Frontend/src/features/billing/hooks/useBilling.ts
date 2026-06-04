import { useQuery, useSuspenseQuery } from '@tanstack/react-query';
import { billingApi } from '../api/billingApi';

export const billingKeys = {
  byId: (id: string) => ['billing', id] as const,
  pixData: (id: string) => ['billing', id, 'pix'] as const,
};

/** Hook para buscar dados do billing (com Suspense) */
export function useBilling(billingId: string, isGuest = false) {
  return useSuspenseQuery({
    queryKey: [...billingKeys.byId(billingId), isGuest],
    queryFn: () => isGuest ? billingApi.getGuestById(billingId) : billingApi.getById(billingId),
  });
}

/**
 * Hook para dados do PIX — polling automático a cada 5s enquanto PENDING.
 * Usa useQuery regular (não Suspense) para não travar o Suspense boundary no polling.
 */
export function usePixData(billingId: string, enabled = true, isGuest = false) {
  return useQuery({
    queryKey: [...billingKeys.pixData(billingId), isGuest],
    queryFn: () => isGuest ? billingApi.getGuestPixData(billingId) : billingApi.getPixData(billingId),
    enabled,
    staleTime: 0,
  });
}

/**
 * Hook para polling do status do billing.
 * Para de fazer refetch quando o status não for mais PENDING.
 */
export function useBillingStatus(billingId: string, isGuest = false) {
  return useQuery({
    queryKey: ['billing', billingId, 'status', isGuest],
    queryFn: () => isGuest ? billingApi.getGuestById(billingId) : billingApi.getById(billingId),
    refetchInterval: (query) => {
      const status = query.state.data?.status;
      if (status === 'PENDING') return 5000; // poll a cada 5s
      return false; // para o polling
    },
    staleTime: 0,
  });
}
