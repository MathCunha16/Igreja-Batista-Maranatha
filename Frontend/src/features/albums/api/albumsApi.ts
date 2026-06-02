import { api } from "@/api/client";
import type {
  AlbumViewResponse,
  PagedAlbumResponse,
  PagedPhotoResponse,
  PhotoViewResponse,
  CreateAlbumRequest,
  CreatePhotoRequest,
  ImportGooglePhotosRequest,
} from "../types";

export const albumsApi = {
  /* ── Public ──────────────────────────────────────────────────── */

  getAll: async (page = 0, size = 12): Promise<PagedAlbumResponse> => {
    const response = await api.get<PagedAlbumResponse>("/albums", {
      params: { page, size },
    });
    return response.data;
  },

  getById: async (id: string): Promise<AlbumViewResponse> => {
    const response = await api.get<AlbumViewResponse>(`/albums/${id}`);
    return response.data;
  },

  getPhotos: async (
    albumId: string,
    page = 0,
    size = 20,
  ): Promise<PagedPhotoResponse> => {
    const response = await api.get<PagedPhotoResponse>(
      `/albums/${albumId}/photos`,
      { params: { page, size } },
    );
    return response.data;
  },

  getPhotoById: async (photoId: string): Promise<PhotoViewResponse> => {
    const response = await api.get<PhotoViewResponse>(
      `/albums/photos/${photoId}`,
    );
    return response.data;
  },

  /* ── Admin (Mutations) ──────────────────────────────────────── */

  create: async (
    request: CreateAlbumRequest,
    file: File,
  ): Promise<AlbumViewResponse> => {
    const formData = new FormData();
    formData.append(
      "request",
      new Blob([JSON.stringify(request)], { type: "application/json" }),
    );
    formData.append("file", file);

    const response = await api.post<AlbumViewResponse>("/albums", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
    return response.data;
  },

  update: async (
    id: string,
    request: CreateAlbumRequest,
    file?: File,
  ): Promise<AlbumViewResponse> => {
    const formData = new FormData();
    formData.append(
      "request",
      new Blob([JSON.stringify(request)], { type: "application/json" }),
    );
    if (file) {
      formData.append("file", file);
    }

    const response = await api.patch<AlbumViewResponse>(
      `/albums/${id}`,
      formData,
      { headers: { "Content-Type": "multipart/form-data" } },
    );
    return response.data;
  },

  delete: async (id: string): Promise<void> => {
    await api.delete(`/albums/${id}`);
  },

  /* ── Photo mutations ────────────────────────────────────────── */

  addPhoto: async (
    albumId: string,
    file: File,
    request?: CreatePhotoRequest,
  ): Promise<PhotoViewResponse> => {
    const formData = new FormData();
    formData.append("file", file);
    if (request) {
      formData.append(
        "request",
        new Blob([JSON.stringify(request)], { type: "application/json" }),
      );
    }

    const response = await api.post<PhotoViewResponse>(
      `/albums/${albumId}/photos`,
      formData,
      { headers: { "Content-Type": "multipart/form-data" } },
    );
    return response.data;
  },

  addPhotosSequentially: async (
    albumId: string,
    items: Array<{ file: File; request?: CreatePhotoRequest }>,
    onProgress?: (result: {
      index: number;
      total: number;
      fileName: string;
      status: "success" | "error";
      photo?: PhotoViewResponse;
      error?: Error;
    }) => void,
  ): Promise<{
    successful: PhotoViewResponse[];
    failed: Array<{ index: number; fileName: string; error: Error }>;
  }> => {
    const successful: PhotoViewResponse[] = [];
    const failed: Array<{ index: number; fileName: string; error: Error }> = [];

    for (const [index, item] of items.entries()) {
      try {
        const photo = await albumsApi.addPhoto(albumId, item.file, item.request);
        successful.push(photo);
        onProgress?.({
          index,
          total: items.length,
          fileName: item.file.name,
          status: "success",
          photo,
        });
      } catch (error) {
        const normalizedError =
          error instanceof Error ? error : new Error("Falha ao enviar a foto.");

        failed.push({
          index,
          fileName: item.file.name,
          error: normalizedError,
        });

        onProgress?.({
          index,
          total: items.length,
          fileName: item.file.name,
          status: "error",
          error: normalizedError,
        });
      }
    }

    return { successful, failed };
  },

  updatePhotoCaption: async (
    photoId: string,
    request: CreatePhotoRequest,
  ): Promise<PhotoViewResponse> => {
    const response = await api.patch<PhotoViewResponse>(
      `/albums/photos/${photoId}`,
      request,
    );
    return response.data;
  },

  deletePhoto: async (photoId: string): Promise<void> => {
    await api.delete(`/albums/photos/${photoId}`);
  },

  importGooglePhotos: async (
    albumId: string,
    request: ImportGooglePhotosRequest,
  ): Promise<void> => {
    await api.post(`/albums/${albumId}/import-google-photos`, request);
  },
};
