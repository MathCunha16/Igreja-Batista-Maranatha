/** Metadata for a paginated API response */
export interface PageMetadata {
  size: number;
  number: number;
  totalElements: number;
  totalPages: number;
}

/** Album view returned from the API */
export interface AlbumViewResponse {
  id: string;
  title: string;
  description: string | null;
  coverPhotoUrl: string | null;
  cultoId: string | null;
  eventId: string | null;
  externalLinkUrl: string | null;
  createdAt: string;
}

/** Photo view returned from the API */
export interface PhotoViewResponse {
  id: string;
  albumId: string;
  url: string;
  caption: string | null;
  createdAt: string;
}

/** Paginated album list */
export interface PagedAlbumResponse {
  content: AlbumViewResponse[];
  page: PageMetadata;
}

/** Paginated photo list */
export interface PagedPhotoResponse {
  content: PhotoViewResponse[];
  page: PageMetadata;
}

// ── Admin / Mutation types ──────────────────────────────────────

/** Payload for creating or updating an album */
export interface CreateAlbumRequest {
  title: string;
  description?: string;
  cultoId?: string;
  eventId?: string;
  externalLinkUrl?: string;
}

/** Payload for creating or updating a photo caption */
export interface CreatePhotoRequest {
  caption?: string;
}

/** Payload for importing photos from Google Photos */
export interface ImportGooglePhotosRequest {
  googlePhotosUrl: string;
}

/** Payload for Google Photos import SSE event notifications */
export interface PhotoImportEvent {
  albumId: string;
  adminId?: string;
  status: string;
  errorMessage?: string | null;
}

