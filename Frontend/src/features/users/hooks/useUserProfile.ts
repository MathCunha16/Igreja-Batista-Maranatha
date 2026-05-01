import { useSuspenseQuery } from '@tanstack/react-query';
import { useAuthStore } from '@/store/useAuthStore';
import { usersApi } from '../api/usersApi';

export const userKeys = {
  me: () => ['user', 'me'] as const,
  details: (id: string) => ['user', 'details', id] as const,
  summary: (id: string) => ['user', 'summary', id] as const,
  list: (page: number, size: number) => ['users', 'list', { page, size }] as const,
  search: (query: string, page: number, size: number) => ['users', 'search', { query, page, size }] as const,
};

/** Hook para obter o perfil resumido do usuário autenticado */
export function useUserProfile() {
  const accessToken = useAuthStore((state) => state.accessToken);

  return useSuspenseQuery({
    queryKey: userKeys.me(),
    queryFn: async () => {
      if (!accessToken) return null;
      return usersApi.getMe();
    },
  });
}

/** Hook para obter detalhes completos de um usuário */
export function useUserDetails(userId: string) {
  return useSuspenseQuery({
    queryKey: userKeys.details(userId),
    queryFn: () => usersApi.getDetails(userId),
    enabled: !!userId,
  });
}