package br.com.maranatha.application.impl.event.ticket;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.ticket.GetAllTicketsByEventUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetAllTicketsByEventImpl implements GetAllTicketsByEventUseCase {

    private final EventTicketRepositoryPort eventTicketRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;

    public GetAllTicketsByEventImpl(EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        this.eventTicketRepositoryPort = eventTicketRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventTicket> execute(UUID eventId, int page, int size) {

        if (!eventRepositoryPort.existsById(eventId)) {
            throw new ResourceNotFoundException("Event", eventId);
        }
        
        return eventTicketRepositoryPort.findAllByEventId(eventId, page, size);
    }
}
