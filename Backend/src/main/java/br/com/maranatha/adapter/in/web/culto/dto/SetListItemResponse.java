package br.com.maranatha.adapter.in.web.culto.dto;

import java.util.UUID;

public record SetListItemResponse(
        UUID songId,
        String title,
        String artist,
        int position
) {
}
