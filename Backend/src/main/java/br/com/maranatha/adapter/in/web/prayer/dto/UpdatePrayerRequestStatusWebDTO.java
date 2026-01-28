package br.com.maranatha.adapter.in.web.prayer.dto;

import br.com.maranatha.domain.model.enums.PrayerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdatePrayerRequestStatusWebDTO(
        @Schema(description = "Update status (RECEIVED, PRAYED)")
        @NotNull(message = "Status is required")
        PrayerStatus status
) {
}