import { api } from '@/api/client';
import type {
  CreatePrayerRequestDTO,
  UpdatePrayerRequestStatusDTO,
  PrayerFeedResponse,
  PagedPrayerResponse,
} from '../types';

export const prayerRequestsApi = {
  /** GET /prayer-requests — Feed público (requer autenticação) */
  listPublic: async (page = 0, size = 10): Promise<PagedPrayerResponse> => {
    const response = await api.get<PagedPrayerResponse>('/prayer-requests', {
      params: { page, size },
    });
    return response.data;
  },

  /** GET /prayer-requests/mine — Meus pedidos (requer autenticação) */
  listMine: async (page = 0, size = 10): Promise<PagedPrayerResponse> => {
    const response = await api.get<PagedPrayerResponse>('/prayer-requests/mine', {
      params: { page, size },
    });
    return response.data;
  },

  /** GET /prayer-requests/admin — Todos os pedidos (requer ADMIN) */
  listAdmin: async (page = 0, size = 10): Promise<PagedPrayerResponse> => {
    const response = await api.get<PagedPrayerResponse>('/prayer-requests/admin', {
      params: { page, size },
    });
    return response.data;
  },

  /** POST /prayer-requests — Criar pedido (público) */
  create: async (dto: CreatePrayerRequestDTO): Promise<PrayerFeedResponse> => {
    const response = await api.post<PrayerFeedResponse>('/prayer-requests', dto);
    return response.data;
  },

  /** PATCH /prayer-requests/{id}/status — Atualizar status (ADMIN) */
  updateStatus: async (id: string, dto: UpdatePrayerRequestStatusDTO): Promise<PrayerFeedResponse> => {
    const response = await api.patch<PrayerFeedResponse>(`/prayer-requests/${id}/status`, dto);
    return response.data;
  },

  /** DELETE /prayer-requests/{id} — Deletar (autor ou ADMIN) */
  delete: async (id: string): Promise<void> => {
    await api.delete(`/prayer-requests/${id}`);
  },
};
