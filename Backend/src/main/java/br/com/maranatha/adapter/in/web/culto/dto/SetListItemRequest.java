package br.com.maranatha.adapter.in.web.culto.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SetListItemRequest(
        @NotNull(message = "songId is required")
        UUID songId,

        @NotNull(message = "position is required")
        @Min(value = 1, message = "position must be at least 1")
        Integer position
) {
}
