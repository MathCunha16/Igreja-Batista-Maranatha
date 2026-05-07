package br.com.maranatha.adapter.in.web.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String fullName,
        String role,
        String profileImageUrl,
        @Schema(description = "Indicates if the user profile is complete (CPF and Phone are present)", example = "true")
        boolean isProfileComplete
) {
}
