import type { PageMetadata } from "@/features/cultos/types";

export interface SongResponse {
  id: string;
  title: string;
  artist: string;
  createdAt: string;
  updatedAt: string;
}

export interface PagedSongResponse {
  content: SongResponse[];
  page: PageMetadata;
}

export interface CreateSongRequest {
  title: string;
  artist: string;
}

export interface UpdateSongRequest {
  title?: string;
  artist?: string;
}
