package br.com.maranatha.adapter.in.web.culto.dto;

import java.util.UUID;

public record SetListItemRequest(
        UUID songId,
        Integer position
) {
}
