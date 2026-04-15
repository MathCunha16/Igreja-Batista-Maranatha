package br.com.maranatha.application.port.in.event.registration;

import java.util.UUID;

public record CreateRegistrationCommand(
        UUID eventId,
        UUID ticketId,
        UUID userId,
        String accessCode
) {
}
