package br.com.maranatha.adapter.in.web.album.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record CreateAlbumRequest(
        @NotBlank(message = "Title is required")
        String title,
        String description,
        UUID cultoId,
        UUID eventId,
        String externalLinkUrl
) {
}
