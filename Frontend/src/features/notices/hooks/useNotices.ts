import { useSuspenseQuery } from '@tanstack/react-query';
import { noticesApi } from '../api/noticesApi';

export const noticeKeys = {
  all: (page: number, size: number) => ['notices', { page, size }] as const,
};

export function useNotices(page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: noticeKeys.all(page, size),
    queryFn: () => noticesApi.getAll(page, size),
  });
}
