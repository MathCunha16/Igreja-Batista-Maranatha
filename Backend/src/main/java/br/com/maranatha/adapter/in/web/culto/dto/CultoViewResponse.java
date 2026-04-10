package br.com.maranatha.adapter.in.web.culto.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CultoViewResponse(
        UUID id,
        String title,
        LocalDateTime date,
        String description,
        String preacherName,
        String documentUrl,
        String youtubeVideoId,
        String thumbnailUrl,
        List<SetListItemResponse> setList,
        LocalDateTime createdAt
) {
}
