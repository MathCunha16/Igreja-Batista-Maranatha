import { useSuspenseQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ministriesApi } from '../api/ministriesApi';
import type { CreateMinistryRequest, AddMembersRequest, RemoveMembersRequest } from '../types';

export function useMinistries(page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: ['ministries', page, size],
    queryFn: () => ministriesApi.getAll(page, size),
  });
}

export function useMyMinistries(page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: ['ministries', 'my-ministries', page, size],
    queryFn: () => ministriesApi.getMyMinistries(page, size),
  });
}

export function useMinistry(ministryId: string) {
  return useSuspenseQuery({
    queryKey: ['ministries', ministryId],
    queryFn: () => ministriesApi.getById(ministryId),
  });
}

export function useMinistryMembers(ministryId: string, page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: ['ministries', ministryId, 'members', page, size],
    queryFn: () => ministriesApi.getMembers(ministryId, page, size),
  });
}

export function useCreateMinistry() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ request, file }: { request: CreateMinistryRequest; file: File }) =>
      ministriesApi.create(request, file),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['ministries'] });
    },
  });
}

export function useUpdateMinistry() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ ministryId, request, file }: { ministryId: string; request: Partial<CreateMinistryRequest>; file?: File | null }) =>
      ministriesApi.update(ministryId, request, file),
    onSuccess: (_, { ministryId }) => {
      queryClient.invalidateQueries({ queryKey: ['ministries'] });
      queryClient.invalidateQueries({ queryKey: ['ministries', ministryId] });
    },
  });
}

export function useDeleteMinistry() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (ministryId: string) => ministriesApi.delete(ministryId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['ministries'] });
    },
  });
}

export function useAddMinistryMembers(ministryId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: AddMembersRequest) => ministriesApi.addMembers(ministryId, request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['ministries', ministryId, 'members'] });
    },
  });
}

export function useRemoveMinistryMembers(ministryId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: RemoveMembersRequest) => ministriesApi.removeMembers(ministryId, request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['ministries', ministryId, 'members'] });
    },
  });
}

export function useUpdateMinistryMemberRole(ministryId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ memberId, role }: { memberId: string, role: string }) => ministriesApi.updateMemberRole(ministryId, memberId, role),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['ministries', ministryId, 'members'] });
    },
  });
}
