package br.com.maranatha.adapter.in.web.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserDetailResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        String cpf,
        String role,
        String profileImageUrl,
        LocalDateTime createdAt,
        @Schema(description = "Indicates if the user profile is complete (CPF and Phone are present)", example = "true")
        boolean isProfileComplete
) {
}
