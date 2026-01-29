package br.com.maranatha.adapter.in.web.prayer.dto;

import br.com.maranatha.domain.model.enums.PrayerStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

public record PrayerFeedResponse(
        @Schema(description = "The unique identifier of the prayer request")
        UUID id,
        @Schema(description = "The text of the prayer request")
        String text,
        @Schema(description = "Name of author (or 'Anônimo' if anonymous/hidden)")
        String authorName,
        @Schema(description = "The date and time when the prayer request was created")
        LocalDateTime createdAt,
        @Schema(description = "Current status of the request (RECEIVED, PRAYED)")
        PrayerStatus status
) {
}
