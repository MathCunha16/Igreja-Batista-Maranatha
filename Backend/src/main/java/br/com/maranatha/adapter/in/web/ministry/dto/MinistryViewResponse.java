package br.com.maranatha.adapter.in.web.ministry.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record MinistryViewResponse(
        UUID id,
        String name,
        String description,
        UUID leaderId,
        String imageUrl,
        LocalDateTime createdAt
) {
}
