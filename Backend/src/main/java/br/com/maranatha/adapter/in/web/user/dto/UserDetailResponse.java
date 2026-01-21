package br.com.maranatha.adapter.in.web.user.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserDetailResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        String cpf,
        String role,
        String profileImageKey,
        LocalDateTime createdAt
) {
}
