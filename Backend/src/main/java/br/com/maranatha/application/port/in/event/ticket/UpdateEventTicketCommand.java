package br.com.maranatha.application.port.in.event.ticket;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateEventTicketCommand(
        UUID id,
        UUID eventId,
        String title,
        String description,
        BigDecimal price,
        int quantityTotal,
        boolean requiresAccessCode,
        String accessCode
) {
}
