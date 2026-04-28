import { useSuspenseQuery } from '@tanstack/react-query';
import { prayerRequestsApi } from '../api/prayerRequestsApi';

export const prayerRequestKeys = {
  public: (page: number, size: number) => ['prayer-requests', 'public', { page, size }] as const,
  mine: (page: number, size: number) => ['prayer-requests', 'mine', { page, size }] as const,
  admin: (page: number, size: number) => ['prayer-requests', 'admin', { page, size }] as const,
};

export function usePublicPrayerFeed(page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: prayerRequestKeys.public(page, size),
    queryFn: () => prayerRequestsApi.listPublic(page, size),
  });
}

export function useMyPrayerRequests(page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: prayerRequestKeys.mine(page, size),
    queryFn: () => prayerRequestsApi.listMine(page, size),
  });
}

export function useAdminPrayerRequests(page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: prayerRequestKeys.admin(page, size),
    queryFn: () => prayerRequestsApi.listAdmin(page, size),
  });
}
