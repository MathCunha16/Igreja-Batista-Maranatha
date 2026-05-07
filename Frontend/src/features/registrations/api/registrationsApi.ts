import { api } from '@/api/client';
import type {
  CreateRegistrationRequest,
  PagedRegistrationResponse,
  RegistrationViewResponse,
} from '../types';

export const registrationsApi = {
  /** POST /events/{eventId}/registrations — Criar inscrição */
  create: async (
    eventId: string,
    request: CreateRegistrationRequest
  ): Promise<RegistrationViewResponse> => {
    const { data } = await api.post(
      `/events/${eventId}/registrations`,
      request
    );
    return data;
  },

  /** GET /events/{eventId}/registrations — Listar inscrições do evento (ADMIN) */
  getAllByEvent: async (
    eventId: string,
    page = 0,
    size = 20
  ): Promise<PagedRegistrationResponse> => {
    const { data } = await api.get(`/events/${eventId}/registrations`, {
      params: { page, size },
    });
    return data;
  },

  /** GET /registrations/me — Minhas inscrições */
  getMyRegistrations: async (
    page = 0,
    size = 10
  ): Promise<PagedRegistrationResponse> => {
    const { data } = await api.get('/registrations/me', {
      params: { page, size },
    });
    return data;
  },

  /** GET /registrations/{id} — Detalhe de uma inscrição */
  getById: async (id: string): Promise<RegistrationViewResponse> => {
    const { data } = await api.get(`/registrations/${id}`);
    return data;
  },

  /** PATCH /registrations/{id}/cancel — Cancelar inscrição */
  cancel: async (registrationId: string): Promise<RegistrationViewResponse> => {
    const { data } = await api.patch(`/registrations/${registrationId}/cancel`);
    return data;
  },

  /** PATCH /registrations/check-in — Realizar check-in */
  checkIn: async (qrCodePayload: string): Promise<RegistrationViewResponse> => {
    const { data } = await api.patch('/registrations/check-in', { qrCodePayload });
    return data;
  },

  /** GET /registrations/{id}/qrcode — Obter QR Code (retorna blob) */
  getQrCode: async (registrationId: string): Promise<Blob> => {
    const { data } = await api.get(`/registrations/${registrationId}/qrcode`, {
      responseType: 'blob',
    });
    return data;
  },
};
