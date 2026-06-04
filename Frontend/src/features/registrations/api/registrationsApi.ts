import { api } from '@/api/client';
import type {
  CreateGuestRegistrationRequest,
  CreateRegistrationRequest,
  PagedRegistrationResponse,
  RegistrationViewResponse,
} from '../types';

export const registrationsApi = {
  /** POST /events/{eventId}/registrations — Create registration (logged in user) */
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

  /**
   * POST /events/{eventId}/registrations/guest
   * Creates account (if it doesn't exist) and registers the user in a single flow.
   * Used by both guests and logged in users with incomplete profiles.
   */
  createForGuest: async (
    eventId: string,
    request: CreateGuestRegistrationRequest
  ): Promise<RegistrationViewResponse> => {
    const { data } = await api.post(
      `/events/${eventId}/registrations/guest`,
      request
    );
    return data;
  },

  /** GET /events/{eventId}/registrations — List event registrations (ADMIN) */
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

  /** GET /registrations/me — My registrations */
  getMyRegistrations: async (
    page = 0,
    size = 10
  ): Promise<PagedRegistrationResponse> => {
    const { data } = await api.get('/registrations/me', {
      params: { page, size },
    });
    return data;
  },

  /** GET /registrations/{id} — Registration details */
  getById: async (id: string): Promise<RegistrationViewResponse> => {
    const { data } = await api.get(`/registrations/${id}`);
    return data;
  },

  /** PATCH /registrations/{id}/cancel — Cancel registration */
  cancel: async (registrationId: string): Promise<RegistrationViewResponse> => {
    const { data } = await api.patch(`/registrations/${registrationId}/cancel`);
    return data;
  },

  /** PATCH /registrations/check-in — Perform check-in */
  checkIn: async (qrCodePayload: string): Promise<RegistrationViewResponse> => {
    const { data } = await api.patch('/registrations/check-in', { qrCodePayload });
    return data;
  },

  /** GET /registrations/{id}/qrcode — Get QR Code (returns blob) */
  getQrCode: async (registrationId: string): Promise<Blob> => {
    const { data } = await api.get(`/registrations/${registrationId}/qrcode`, {
      responseType: 'blob',
    });
    return data;
  },
};
