import { api } from "@/api/client";
import type { SongResponse, PagedSongResponse, CreateSongRequest, UpdateSongRequest } from "../types";

export const songsApi = {
  getAll: async (page = 0, size = 10): Promise<PagedSongResponse> => {
    const response = await api.get<PagedSongResponse>("/songs", {
      params: { page, size },
    });
    return response.data;
  },
  search: async (query: string, page = 0, size = 10): Promise<PagedSongResponse> => {
    const response = await api.get<PagedSongResponse>("/songs/search", {
      params: { query, page, size },
    });
    return response.data;
  },

  create: async (request: CreateSongRequest): Promise<SongResponse> => {
    const response = await api.post<SongResponse>("/songs", request);
    return response.data;
  },

  update: async (id: string, request: UpdateSongRequest): Promise<SongResponse> => {
    const response = await api.patch<SongResponse>(`/songs/${id}`, request);
    return response.data;
  },

  delete: async (id: string): Promise<void> => {
    await api.delete(`/songs/${id}`);
  },
};
