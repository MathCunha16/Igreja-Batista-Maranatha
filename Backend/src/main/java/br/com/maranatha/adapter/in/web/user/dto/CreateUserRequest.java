package br.com.maranatha.adapter.in.web.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank
        @Size(min = 3, max = 100, message = "Full name must be between 3 and 100 characters")
        String fullName,

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 6, message = "Password too short, min 6 characters")
        @Size(max = 128, message = "Password too long, max 128 characters")
        String password
) {
}
