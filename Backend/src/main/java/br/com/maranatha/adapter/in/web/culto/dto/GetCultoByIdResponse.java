package br.com.maranatha.adapter.in.web.culto.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detailed response for a worship service with linked album information")
public record GetCultoByIdResponse(
        @Schema(description = "Culto identifier")
        UUID id,
        @Schema(description = "Culto title", example = "Culto de Domingo")
        String title,
        @Schema(description = "Date and time of the culto", example = "2026-04-27T19:00:00")
        LocalDateTime date,
        @Schema(description = "Culto description", example = "Celebração com louvor e ministração da Palavra")
        String description,
        @Schema(description = "Name of the preacher", example = "Pr. João Silva")
        String preacherName,
        @Schema(description = "Optional external document URL", example = "https://docs.google.com/document/d/abc123")
        String documentUrl,
        @Schema(description = "YouTube video identifier extracted from the provided URL", example = "dQw4w9WgXcQ")
        String youtubeVideoId,
        @Schema(description = "Resolved thumbnail URL, either from uploaded storage or YouTube")
        String thumbnailUrl,
        @Schema(description = "Ordered setlist for the culto")
        List<SetListItemResponse> setList,
        @Schema(description = "Creation timestamp", example = "2026-04-20T14:30:00")
        LocalDateTime createdAt,
        @Schema(description = "UUID of the linked album, if it exists", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID linkedAlbumId
) {
    
}
