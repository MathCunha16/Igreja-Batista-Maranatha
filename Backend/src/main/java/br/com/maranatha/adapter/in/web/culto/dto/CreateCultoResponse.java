package br.com.maranatha.adapter.in.web.culto.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateCultoResponse(
        UUID id,
        String title,
        LocalDateTime date,
        String description,
        String preacherName,
        String documentUrl,
        String youtubeVideoId,
        String thumbnailUrl,
        LocalDateTime createdAt
) {
}
