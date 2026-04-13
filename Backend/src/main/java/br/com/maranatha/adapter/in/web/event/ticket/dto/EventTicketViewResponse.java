package br.com.maranatha.adapter.in.web.event.ticket.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record EventTicketViewResponse(
        UUID id,
        UUID eventId,
        String title,
        String description,
        BigDecimal price,
        int quantityTotal,
        int quantitySold,
        boolean requiresAccessCode,
        boolean active,
        boolean isSoldOut,
        boolean isAvailable,
        LocalDateTime createdAt
) {
}
