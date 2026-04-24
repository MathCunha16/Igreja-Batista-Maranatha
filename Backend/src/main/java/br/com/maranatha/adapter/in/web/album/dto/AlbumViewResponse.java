package br.com.maranatha.adapter.in.web.album.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AlbumViewResponse(
        UUID id,
        String title,
        String description,
        String coverPhotoUrl,
        UUID cultoId,
        UUID eventId,
        String externalLinkUrl,
        LocalDateTime createdAt
) {
}
