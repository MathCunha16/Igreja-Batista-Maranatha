package br.com.maranatha.application.port.in.event.ticket;

import java.util.UUID;

public interface DeactivateEventTicketUseCase {
    void execute(UUID id, UUID eventId);
}
