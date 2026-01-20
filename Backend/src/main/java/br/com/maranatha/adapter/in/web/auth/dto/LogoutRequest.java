package br.com.maranatha.adapter.in.web.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(
        @NotBlank(message = "Refresh Token is required")
        String refreshToken
) {
}
