import { api } from '@/api/client';
import type { 
  CreateEventTicketRequest,
  EventTicketViewResponse,
  PagedTicketResponse,
  UpdateEventTicketRequest
} from '../types';

export const ticketsApi = {
  getAllByEvent: async (eventId: string, page = 0, size = 100): Promise<PagedTicketResponse> => {
    const { data } = await api.get(`/events/${eventId}/tickets`, {
      params: { page, size }
    });
    return data;
  },

  getById: async (eventId: string, ticketId: string): Promise<EventTicketViewResponse> => {
    const { data } = await api.get(`/events/${eventId}/tickets/${ticketId}`);
    return data;
  },

  create: async (eventId: string, request: CreateEventTicketRequest): Promise<EventTicketViewResponse> => {
    const { data } = await api.post(`/events/${eventId}/tickets`, request);
    return data;
  },

  update: async (eventId: string, ticketId: string, request: UpdateEventTicketRequest): Promise<EventTicketViewResponse> => {
    const { data } = await api.patch(`/events/${eventId}/tickets/${ticketId}`, request);
    return data;
  },

  deactivate: async (eventId: string, ticketId: string): Promise<void> => {
    await api.delete(`/events/${eventId}/tickets/${ticketId}`);
  }
};
