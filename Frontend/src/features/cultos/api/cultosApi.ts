import { api } from "@/api/client";
import type { 
  CultoViewResponse, 
  PagedCultoResponse, 
  CreateCultoRequest, 
  UpdateCultoRequest,
  AddSongRequest,
  ReorderSetlistRequest
} from "../types";

export const cultosApi = {
  getAll: async (page = 0, size = 10): Promise<PagedCultoResponse> => {
    const response = await api.get<PagedCultoResponse>("/cultos", {
      params: { page, size },
    });
    return response.data;
  },

  getById: async (id: string): Promise<CultoViewResponse> => {
    const response = await api.get<CultoViewResponse>(`/cultos/${id}`);
    return response.data;
  },

  search: async (query: string, page = 0, size = 10): Promise<PagedCultoResponse> => {
    const response = await api.get<PagedCultoResponse>("/cultos/search", {
      params: { query, page, size },
    });
    return response.data;
  },

  // ADMIN METHODS
  create: async (request: CreateCultoRequest, file?: File): Promise<CultoViewResponse> => {
    const formData = new FormData();
    formData.append("request", new Blob([JSON.stringify(request)], { type: "application/json" }));
    if (file) {
      formData.append("file", file);
    }
    
    const response = await api.post<CultoViewResponse>("/cultos", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
    return response.data;
  },

  update: async (id: string, request: UpdateCultoRequest, file?: File): Promise<CultoViewResponse> => {
    const formData = new FormData();
    formData.append("request", new Blob([JSON.stringify(request)], { type: "application/json" }));
    if (file) {
      formData.append("file", file);
    }

    const response = await api.patch<CultoViewResponse>(`/cultos/${id}`, formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
    return response.data;
  },

  delete: async (id: string, deleteAlbum: boolean = false): Promise<void> => {
    await api.delete(`/cultos/${id}`, { data: deleteAlbum });
  },

  addSong: async (id: string, request: AddSongRequest): Promise<void> => {
    await api.post(`/cultos/${id}/songs`, request);
  },

  removeSong: async (id: string, songId: string): Promise<void> => {
    await api.delete(`/cultos/${id}/songs/${songId}`);
  },

  reorderSetlist: async (id: string, request: ReorderSetlistRequest): Promise<void> => {
    await api.patch(`/cultos/${id}/songs/reorder`, request);
  }
};
