package br.com.maranatha.adapter.in.web.culto.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Summary response for culto listings")
public record CultoListResponse(
        @Schema(description = "Culto identifier")
        UUID id,
        @Schema(description = "Culto title", example = "Culto de Domingo")
        String title,
        @Schema(description = "Date and time of the culto", example = "2026-04-27T19:00:00")
        LocalDateTime date,
        @Schema(description = "Short culto description")
        String description,
        @Schema(description = "Name of the preacher", example = "Pr. João Silva")
        String preacherName,
        @Schema(description = "Thumbnail URL shown in listings")
        String thumbnailUrl
) {
}
