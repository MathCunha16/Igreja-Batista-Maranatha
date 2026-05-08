import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { registrationsApi } from '../api/registrationsApi';
import type { CreateRegistrationRequest } from '../types';

export const registrationKeys = {
  myRegistrations: (page: number) => ['registrations', 'me', page] as const,
  byEvent: (eventId: string, page: number) => ['registrations', 'event', eventId, page] as const,
  byId: (id: string) => ['registrations', id] as const,
};

/** Hook: minhas inscrições */
export function useMyRegistrations(page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: registrationKeys.myRegistrations(page),
    queryFn: () => registrationsApi.getMyRegistrations(page, size),
  });
}

/** Hook: inscrições de um evento (ADMIN) */
export function useEventRegistrations(eventId: string, page = 0, size = 20) {
  return useSuspenseQuery({
    queryKey: registrationKeys.byEvent(eventId, page),
    queryFn: () => registrationsApi.getAllByEvent(eventId, page, size),
  });
}

/** Hook: criar inscrição */
export function useCreateRegistration() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({
      eventId,
      request,
    }: {
      eventId: string;
      request: CreateRegistrationRequest;
    }) => registrationsApi.create(eventId, request),
    onSuccess: (_, { eventId }) => {
      // Invalidar tickets (quantidade vendida muda) e minhas inscrições
      queryClient.invalidateQueries({ queryKey: ['tickets', eventId] });
      queryClient.invalidateQueries({ queryKey: ['registrations', 'me'] });
      queryClient.invalidateQueries({ queryKey: ['registrations', 'event', eventId] });
    },
  });
}

/** Hook: cancelar inscrição */
export function useCancelRegistration() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (registrationId: string) =>
      registrationsApi.cancel(registrationId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['registrations'] });
    },
  });
}

/** Hook: realizar check-in */
export function useCheckInRegistration() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (qrCodePayload: string) =>
      registrationsApi.checkIn(qrCodePayload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['registrations'] });
    },
  });
}
