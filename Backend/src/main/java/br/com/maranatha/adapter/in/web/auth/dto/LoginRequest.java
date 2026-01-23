package br.com.maranatha.adapter.in.web.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank
        @Email
        String email,
        @NotBlank
        @Size(min = 6, message = "Password too short, min 6 characters")
        @Size(max = 128, message = "Password too long, max 128 characters")
        String password) {
}
