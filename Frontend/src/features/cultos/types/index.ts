export interface SetListItem {
  songId: string;
  title: string;
  artist: string;
  position: number;
}

export interface CultoViewResponse {
  id: string;
  title: string;
  date: string;
  description: string;
  preacherName: string;
  documentUrl?: string;
  youtubeVideoId?: string;
  thumbnailUrl?: string;
  setList: SetListItem[];
  createdAt: string;
}

export interface PageMetadata {
  size: number;
  number: number;
  totalElements: number;
  totalPages: number;
}

export interface PagedCultoResponse {
  content: CultoViewResponse[];
  page: PageMetadata;
}

// ADMIN TYPES

export interface CreateCultoRequest {
  title: string;
  date: string;
  description: string;
  preacherName: string;
  documentUrl?: string;
  youtubeVideoUrl?: string;
  setList?: AddSongRequest[];
}

export interface UpdateCultoRequest {
  title?: string;
  date?: string;
  description?: string;
  preacherName?: string;
  documentUrl?: string;
  youtubeVideoUrl?: string;
}

export interface AddSongRequest {
  songId: string;
  position: number;
}

export interface ReorderSetlistRequest {
  setList: AddSongRequest[];
}
