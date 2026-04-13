package br.com.maranatha.application.impl.event.ticket;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.ticket.DeactivateEventTicketUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeactivateEventTicketImpl implements DeactivateEventTicketUseCase {

    private final EventTicketRepositoryPort eventTicketRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;

    public DeactivateEventTicketImpl(EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        this.eventTicketRepositoryPort = eventTicketRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(UUID id, UUID eventId) {

        if (!eventRepositoryPort.existsById(eventId)) {
            throw new ResourceNotFoundException("Event", eventId);
        }

        if (!eventTicketRepositoryPort.existsByIdAndEventId(id, eventId)) {
            throw new ResourceNotFoundException("Event Ticket", id);
        }

        eventTicketRepositoryPort.deactivateById(id);
    }
}
