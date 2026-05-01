import { api } from '@/api/client';
import type {
  UserSummaryResponse,
  UserDetailResponse,
  UpdateUserRequest,
  UploadPhotoResponse,
  PagedUsersResponse,
} from '../types';

export const usersApi = {
  /** GET /users — Lista todos os usuários (ADMIN) */
  getAll: async (page = 0, size = 10): Promise<PagedUsersResponse> => {
    const response = await api.get<PagedUsersResponse>('/users', {
      params: { page, size },
    });
    return response.data;
  },

  /** GET /users/search — Busca por nome ou email (ADMIN) */
  search: async (query: string, page = 0, size = 10): Promise<PagedUsersResponse> => {
    const response = await api.get<PagedUsersResponse>('/users/search', {
      params: { query, page, size },
    });
    return response.data;
  },

  /** GET /users/me — Perfil resumido do usuário autenticado */
  getMe: async (): Promise<UserSummaryResponse> => {
    const response = await api.get<UserSummaryResponse>('/users/me');
    return response.data;
  },

  /** PATCH /users/me — Atualizar perfil do usuário autenticado */
  updateMe: async (data: UpdateUserRequest): Promise<UserDetailResponse> => {
    const response = await api.patch<UserDetailResponse>('/users/me', data);
    return response.data;
  },

  /** GET /users/{id} — Resumo público de um usuário */
  getById: async (userId: string): Promise<UserSummaryResponse> => {
    const response = await api.get<UserSummaryResponse>(`/users/${userId}`);
    return response.data;
  },

  /** GET /users/details/{id} — Detalhe completo (próprio ou ADMIN) */
  getDetails: async (userId: string): Promise<UserDetailResponse> => {
    const response = await api.get<UserDetailResponse>(`/users/details/${userId}`);
    return response.data;
  },

  /** PATCH /users/{id}/photo — Upload de foto de perfil */
  uploadPhoto: async (userId: string, file: File): Promise<UploadPhotoResponse> => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await api.patch<UploadPhotoResponse>(
      `/users/${userId}/photo`,
      formData,
      { headers: { 'Content-Type': 'multipart/form-data' } }
    );
    return response.data;
  },
};
