package br.com.maranatha.adapter.in.web.user.dto;

import java.util.UUID;

public record CreateUserResponse(
        UUID id,
        String profileImageUrl
) {
}
