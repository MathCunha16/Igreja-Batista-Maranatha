package br.com.maranatha.adapter.out.external.n8n.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record N8nPhotoExtractRequest(
        UUID albumId,
        @NotNull(message = "Google Photos URL is required")
        String googlePhotosUrl,
        UUID adminId
) {
}
