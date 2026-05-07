import { useSuspenseQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ticketsApi } from '../api/ticketsApi';
import type { CreateEventTicketRequest, UpdateEventTicketRequest } from '../types';

export function useTickets(eventId: string, page = 0, size = 100) {
  return useSuspenseQuery({
    queryKey: ['tickets', eventId, page, size],
    queryFn: () => ticketsApi.getAllByEvent(eventId, page, size),
  });
}

export function useCreateTicket() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ eventId, request }: { eventId: string; request: CreateEventTicketRequest }) =>
      ticketsApi.create(eventId, request),
    onSuccess: (_, { eventId }) => {
      queryClient.invalidateQueries({ queryKey: ['tickets', eventId] });
    },
  });
}

export function useUpdateTicket() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ eventId, ticketId, request }: { eventId: string; ticketId: string; request: UpdateEventTicketRequest }) =>
      ticketsApi.update(eventId, ticketId, request),
    onSuccess: (_, { eventId }) => {
      queryClient.invalidateQueries({ queryKey: ['tickets', eventId] });
    },
  });
}

export function useDeactivateTicket() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ eventId, ticketId }: { eventId: string; ticketId: string }) => 
      ticketsApi.deactivate(eventId, ticketId),
    onSuccess: (_, { eventId }) => {
      queryClient.invalidateQueries({ queryKey: ['tickets', eventId] });
    },
  });
}
