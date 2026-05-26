package br.com.maranatha.adapter.in.web.event.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

public record SpecificEventViewResponse(
        UUID id,
        String title,
        String slug,
        String description,
        String location,
        LocalDateTime startDate,
        LocalDateTime endDate,
        String bannerUrl,
        boolean active,
        boolean hasRegistrations,
        LocalDateTime createdAt,
        @Schema(description = "UUID of the linked album, if it exists", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID linkedAlbumId
) {
}
