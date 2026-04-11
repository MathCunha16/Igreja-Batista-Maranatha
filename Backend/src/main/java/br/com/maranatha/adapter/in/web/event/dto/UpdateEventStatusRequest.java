package br.com.maranatha.adapter.in.web.event.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateEventStatusRequest(
        @NotNull
        boolean active
) {
}
