import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { registrationsApi } from '../api/registrationsApi';
import type { CreateGuestRegistrationRequest, CreateRegistrationRequest } from '../types';
import { api } from '@/api/client';
import { useAuthStore } from '@/store/useAuthStore';

export const registrationKeys = {
  myRegistrations: (page: number) => ['registrations', 'me', page] as const,
  byEvent: (eventId: string, page: number) => ['registrations', 'event', eventId, page] as const,
  byId: (id: string) => ['registrations', id] as const,
};

/** Hook: my registrations */
export function useMyRegistrations(page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: registrationKeys.myRegistrations(page),
    queryFn: () => registrationsApi.getMyRegistrations(page, size),
  });
}

/** Hook: event registrations (ADMIN) */
export function useEventRegistrations(eventId: string, page = 0, size = 20) {
  return useSuspenseQuery({
    queryKey: registrationKeys.byEvent(eventId, page),
    queryFn: () => registrationsApi.getAllByEvent(eventId, page, size),
  });
}

/** Hook: create registration (logged in user with complete profile) */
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
      queryClient.invalidateQueries({ queryKey: ['tickets', eventId] });
      queryClient.invalidateQueries({ queryKey: ['registrations', 'me'] });
      queryClient.invalidateQueries({ queryKey: ['registrations', 'event', eventId] });
    },
  });
}

/**
 * Hook: create registration via guest flow.
 * Used for visitors and logged in users with incomplete profiles.
 */
export function useCreateGuestRegistration() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({
      eventId,
      request,
    }: {
      eventId: string;
      request: CreateGuestRegistrationRequest;
    }) => registrationsApi.createForGuest(eventId, request),
    onSuccess: (_, { eventId }) => {
      queryClient.invalidateQueries({ queryKey: ['tickets', eventId] });
      queryClient.invalidateQueries({ queryKey: ['registrations', 'me'] });
      queryClient.invalidateQueries({ queryKey: ['registrations', 'event', eventId] });
    },
  });
}

/**
 * Automatically log in after guest flow.
 * Necessary so the user can access the billing/PIX endpoint
 * immediately after purchase, without needing to log in manually.
 */
export async function autoLoginAfterGuest(
  email: string,
  password: string
): Promise<void> {
  const { data } = await api.post('/auth/login', { email, password });
  useAuthStore
    .getState()
    .setAuthData(data.accessToken, data.refreshToken, data.expiresIn);
}

/** Hook: cancel registration */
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

/** Hook: perform check-in */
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
