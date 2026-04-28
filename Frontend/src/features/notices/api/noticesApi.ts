import { api } from '@/api/client';
import type {
  NoticeViewResponse,
  CreateNoticeRequest,
  UpdateNoticeRequest,
  PagedNoticesResponse,
} from '../types';

export const noticesApi = {
  /** GET /notices — Feed público paginado */
  getAll: async (page = 0, size = 10): Promise<PagedNoticesResponse> => {
    const response = await api.get<PagedNoticesResponse>('/notices', {
      params: { page, size },
    });
    return response.data;
  },

  /**
   * POST /notices — Criar aviso (Admin, multipart)
   * O campo `request` precisa ser enviado como Blob JSON (exigência da API).
   */
  create: async (request: CreateNoticeRequest, file?: File): Promise<NoticeViewResponse> => {
    const formData = new FormData();
    formData.append(
      'request',
      new Blob([JSON.stringify(request)], { type: 'application/json' })
    );
    if (file) {
      formData.append('file', file);
    }
    const response = await api.post<NoticeViewResponse>('/notices', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  },

  /**
   * PATCH /notices/{noticeId} — Atualizar aviso (Admin, multipart)
   */
  update: async (
    noticeId: string,
    request: UpdateNoticeRequest,
    file?: File
  ): Promise<NoticeViewResponse> => {
    const formData = new FormData();
    formData.append(
      'request',
      new Blob([JSON.stringify(request)], { type: 'application/json' })
    );
    if (file) {
      formData.append('file', file);
    }
    const response = await api.patch<NoticeViewResponse>(`/notices/${noticeId}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  },

  /** DELETE /notices/{noticeId} — Deletar aviso (Admin) */
  delete: async (noticeId: string): Promise<void> => {
    await api.delete(`/notices/${noticeId}`);
  },
};
