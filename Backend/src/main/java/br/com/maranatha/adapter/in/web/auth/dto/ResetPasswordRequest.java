package br.com.maranatha.adapter.in.web.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank
        String token,
        @NotBlank
        @Size(min = 6, message = "Password too short, min 6 characters")
        @Size(max = 128, message = "Password too long, max 128 characters")
        String newPassword
) {
}
