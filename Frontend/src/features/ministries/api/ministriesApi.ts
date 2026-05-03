import { api } from '@/api/client';
import type { 
  PagedMinistryResponse, 
  CreateMinistryRequest, 
  MinistryViewResponse,
  PagedMinistryMembersResponse,
  AddMembersRequest,
  RemoveMembersRequest
} from '../types';

export const ministriesApi = {
  getAll: async (page = 0, size = 10): Promise<PagedMinistryResponse> => {
    const { data } = await api.get('/ministries', {
      params: { page, size }
    });
    return data;
  },

  getById: async (ministryId: string): Promise<MinistryViewResponse> => {
    const { data } = await api.get(`/ministries/${ministryId}`);
    return data;
  },

  getMyMinistries: async (page = 0, size = 10): Promise<PagedMinistryResponse> => {
    const { data } = await api.get('/ministries/my-ministries', {
      params: { page, size }
    });
    return data;
  },



  create: async (request: CreateMinistryRequest, file: File): Promise<MinistryViewResponse> => {
    const formData = new FormData();
    formData.append('request', new Blob([JSON.stringify(request)], {
      type: 'application/json'
    }));
    formData.append('file', file);

    const { data } = await api.post('/ministries', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return data;
  },

  update: async (ministryId: string, request: Partial<CreateMinistryRequest>, file?: File | null): Promise<MinistryViewResponse> => {
    const formData = new FormData();
    formData.append('request', new Blob([JSON.stringify(request)], {
      type: 'application/json'
    }));
    if (file) {
      formData.append('file', file);
    }

    const { data } = await api.patch(`/ministries/${ministryId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return data;
  },

  delete: async (ministryId: string): Promise<void> => {
    await api.delete(`/ministries/${ministryId}`);
  },

  getMembers: async (ministryId: string, page = 0, size = 10): Promise<PagedMinistryMembersResponse> => {
    const { data } = await api.get(`/ministries/${ministryId}/members`, {
      params: { page, size }
    });
    return data;
  },

  addMembers: async (ministryId: string, request: AddMembersRequest): Promise<MinistryViewResponse> => {
    const { data } = await api.post(`/ministries/${ministryId}/members`, request);
    return data;
  },

  removeMembers: async (ministryId: string, request: RemoveMembersRequest): Promise<void> => {
    await api.delete(`/ministries/${ministryId}/members`, {
      data: request
    });
  },

  updateMemberRole: async (ministryId: string, memberId: string, role: string): Promise<void> => {
    await api.patch(`/ministries/${ministryId}/members/${memberId}`, { role });
  }
};
