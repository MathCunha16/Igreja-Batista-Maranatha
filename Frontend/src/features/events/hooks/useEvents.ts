import { useSuspenseQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { eventsApi } from '../api/eventsApi';
import type { CreateEventRequest, UpdateEventRequest } from '../types';

export function useEvents(page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: ['events', page, size],
    queryFn: () => eventsApi.getAll(page, size),
  });
}

export function useEvent(eventId: string) {
  return useSuspenseQuery({
    queryKey: ['events', eventId],
    queryFn: () => eventsApi.getById(eventId),
  });
}

export function useEventBySlug(slug: string) {
  return useSuspenseQuery({
    queryKey: ['events', 'slug', slug],
    queryFn: () => eventsApi.getBySlug(slug),
  });
}

export function useCreateEvent() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ request, file }: { request: CreateEventRequest; file: File }) =>
      eventsApi.create(request, file),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['events'] });
    },
  });
}

export function useUpdateEvent() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ eventId, request, file }: { eventId: string; request: UpdateEventRequest; file?: File | null }) =>
      eventsApi.update(eventId, request, file),
    onSuccess: (_, { eventId }) => {
      queryClient.invalidateQueries({ queryKey: ['events'] });
      queryClient.invalidateQueries({ queryKey: ['events', eventId] });
    },
  });
}

export function useUpdateEventStatus() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ eventId, active }: { eventId: string; active: boolean }) =>
      eventsApi.updateStatus(eventId, active),
    onSuccess: (_, { eventId }) => {
      queryClient.invalidateQueries({ queryKey: ['events'] });
      queryClient.invalidateQueries({ queryKey: ['events', eventId] });
    },
  });
}

export function useDeleteEvent() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (eventId: string) => eventsApi.delete(eventId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['events'] });
    },
  });
}

export function useCancelEvent() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (eventId: string) => eventsApi.cancel(eventId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['events'] });
    },
  });
}
