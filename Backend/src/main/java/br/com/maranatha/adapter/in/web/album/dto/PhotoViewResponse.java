package br.com.maranatha.adapter.in.web.album.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record PhotoViewResponse(
        UUID id,
        UUID albumId,
        String url,
        String caption,
        LocalDateTime createdAt
) {
}
