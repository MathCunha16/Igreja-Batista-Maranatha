package br.com.maranatha.adapter.in.web.event.registration.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckInRequest(
        @NotBlank
        String qrCodePayload
) {
}
