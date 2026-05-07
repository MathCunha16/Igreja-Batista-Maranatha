package br.com.maranatha.adapter.in.web.event.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record EventViewResponse(
        UUID id,
        String title,
        String slug,
        String description,
        String location,
        LocalDateTime startDate,
        LocalDateTime endDate,
        String bannerUrl,
        boolean active,
        boolean hasRegistrations,
        LocalDateTime createdAt
) {
}
