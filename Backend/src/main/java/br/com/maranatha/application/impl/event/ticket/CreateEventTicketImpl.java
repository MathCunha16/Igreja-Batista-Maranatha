package br.com.maranatha.application.impl.event.ticket;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.ticket.CreateEventTicketCommand;
import br.com.maranatha.application.port.in.event.ticket.CreateEventTicketUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreateEventTicketImpl implements CreateEventTicketUseCase {

    private final EventTicketRepositoryPort eventTicketRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;

    public CreateEventTicketImpl(EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        this.eventTicketRepositoryPort = eventTicketRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
    }

    @Override
    @Transactional
    public EventTicket execute(CreateEventTicketCommand command) {

        if (command.requiresAccessCode() && (command.accessCode() == null || command.accessCode().isBlank())) {
            throw new BusinessRuleException("Access code is required when requiresAccessCode is true");
        }

        if (!eventRepositoryPort.existsById(command.eventId())) {
            throw new ResourceNotFoundException("Event", command.eventId());
        }

        EventTicket eventTicket = new EventTicket();
        eventTicket.setId(UUID.randomUUID());
        eventTicket.setEventId(command.eventId());
        eventTicket.setTitle(command.title());
        eventTicket.setDescription(command.description());
        eventTicket.setPrice(command.price());
        eventTicket.setQuantityTotal(command.quantityTotal());
        eventTicket.setQuantitySold(0);
        eventTicket.setRequiresAccessCode(command.requiresAccessCode());

        if (command.accessCode() != null) {
            eventTicket.setAccessCode(command.accessCode().toUpperCase().trim());
        }

        eventTicket.setActive(true);
        eventTicket.setCreatedAt(LocalDateTime.now());
        return eventTicketRepositoryPort.save(eventTicket);
    }
}
