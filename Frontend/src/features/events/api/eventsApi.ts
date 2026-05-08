import { api } from '@/api/client';
import type { 
  PagedEventResponse, 
  CreateEventRequest, 
  EventViewResponse,
  UpdateEventRequest
} from '../types';

export const eventsApi = {
  getAll: async (page = 0, size = 10): Promise<PagedEventResponse> => {
    const { data } = await api.get('/events', {
      params: { page, size }
    });
    return data;
  },

  getById: async (eventId: string): Promise<EventViewResponse> => {
    const { data } = await api.get(`/events/${eventId}`);
    return data;
  },
  
  getBySlug: async (slug: string): Promise<EventViewResponse> => {
    const { data } = await api.get(`/events/slug/${slug}`);
    return data;
  },

  create: async (request: CreateEventRequest, file: File): Promise<EventViewResponse> => {
    const formData = new FormData();
    formData.append('request', new Blob([JSON.stringify(request)], {
      type: 'application/json'
    }));
    formData.append('file', file);

    const { data } = await api.post('/events', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return data;
  },

  update: async (eventId: string, request: UpdateEventRequest, file?: File | null): Promise<EventViewResponse> => {
    const formData = new FormData();
    formData.append('request', new Blob([JSON.stringify(request)], {
      type: 'application/json'
    }));
    if (file) {
      formData.append('file', file);
    }

    const { data } = await api.patch(`/events/${eventId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return data;
  },
  
  updateStatus: async (eventId: string, active: boolean): Promise<void> => {
    await api.patch(`/events/${eventId}/status`, { active });
  },

  delete: async (eventId: string): Promise<void> => {
    await api.delete(`/events/${eventId}`);
  },

  cancel: async (eventId: string): Promise<void> => {
    await api.patch(`/events/${eventId}/cancel`);
  }
};
