package br.com.maranatha.adapter.in.web.user.dto;

import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String fullName,
        String role,
        String profileImageUrl
) {
}
