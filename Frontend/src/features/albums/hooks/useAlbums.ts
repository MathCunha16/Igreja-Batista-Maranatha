import {
  keepPreviousData,
  useQuery,
  useSuspenseQuery,
} from "@tanstack/react-query";
import { albumsApi } from "../api/albumsApi";

/** Paginated album listing (non-suspense, used in grids with manual pagination) */
export function useAlbums(page = 0, size = 12) {
  return useQuery({
    queryKey: ["albums", { page, size }],
    queryFn: () => albumsApi.getAll(page, size),
    placeholderData: keepPreviousData,
  });
}

/** Single album by ID (Suspense) */
export function useAlbum(id: string) {
  return useSuspenseQuery({
    queryKey: ["albums", id],
    queryFn: () => albumsApi.getById(id),
  });
}

/** Paginated photos for an album (Suspense-first) */
export function useAlbumPhotos(albumId: string, page = 0, size = 20) {
  return useSuspenseQuery({
    queryKey: ["albums", albumId, "photos", { page, size }],
    queryFn: () => albumsApi.getPhotos(albumId, page, size),
  });
}

/** Photo details by id (Suspense) */
export function useAlbumPhoto(photoId: string) {
  return useSuspenseQuery({
    queryKey: ["albums", "photos", photoId],
    queryFn: () => albumsApi.getPhotoById(photoId),
  });
}

/** Paginated photos for admin tables/grids with previous-page persistence */
export function useAlbumPhotosPreview(albumId: string, page = 0, size = 20) {
  return useQuery({
    queryKey: ["albums", albumId, "photos", { page, size }],
    queryFn: () => albumsApi.getPhotos(albumId, page, size),
    placeholderData: keepPreviousData,
  });
}
