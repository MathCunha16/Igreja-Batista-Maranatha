package br.com.maranatha.adapter.in.web.song.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record SongResponse(
        UUID id,
        String title,
        String artist,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
