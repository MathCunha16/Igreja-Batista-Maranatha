package br.com.maranatha.application.impl.event.ticket;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.ticket.GetTicketByIdAndEventIdUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetTicketByIdAndEventIdImpl implements GetTicketByIdAndEventIdUseCase {

    private final EventTicketRepositoryPort eventTicketRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;

    public GetTicketByIdAndEventIdImpl(EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        this.eventTicketRepositoryPort = eventTicketRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public EventTicket execute(UUID id, UUID eventId) {

        if (!eventRepositoryPort.existsById(eventId)) {
            throw new ResourceNotFoundException("Event", eventId);
        }

        return eventTicketRepositoryPort.findByIdAndEventId(id, eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event Ticket", id));
    }
}
