import { api } from "@/api/client";
import type { SongResponse, PagedSongResponse, CreateSongRequest } from "../types";

export const songsApi = {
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
};
