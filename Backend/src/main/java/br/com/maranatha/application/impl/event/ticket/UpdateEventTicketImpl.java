package br.com.maranatha.application.impl.event.ticket;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.ticket.UpdateEventTicketCommand;
import br.com.maranatha.application.port.in.event.ticket.UpdateEventTicketUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class UpdateEventTicketImpl implements UpdateEventTicketUseCase {

    private final EventTicketRepositoryPort eventTicketRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;

    public UpdateEventTicketImpl(EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        this.eventTicketRepositoryPort = eventTicketRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
    }

    @Override
    @Transactional
    public EventTicket execute(UpdateEventTicketCommand command) {

        if (!eventRepositoryPort.existsById(command.eventId())) {
            throw new ResourceNotFoundException("Event", command.eventId());
        }

        if (command.requiresAccessCode() && (command.accessCode() == null || command.accessCode().isBlank())) {
            throw new BusinessRuleException("Access code is required when requiresAccessCode is true");
        }

        EventTicket eventTicket = eventTicketRepositoryPort.findByIdAndEventId(command.id(), command.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event Ticket", command.id()));

        if (command.quantityTotal() < eventTicket.getQuantitySold()) {
            throw new BusinessRuleException(
                    "Cannot set quantityTotal to " + command.quantityTotal() +
                            " because " + eventTicket.getQuantitySold() + " tickets have already been sold."
            );
        }

        eventTicket.setTitle(command.title());
        eventTicket.setDescription(command.description());
        eventTicket.setPrice(command.price());
        eventTicket.setQuantityTotal(command.quantityTotal());
        eventTicket.setRequiresAccessCode(command.requiresAccessCode());
        if (command.accessCode() != null) {
            eventTicket.setAccessCode(command.accessCode().toUpperCase().trim());
        }
        else {
            eventTicket.setAccessCode(null);
        }
        eventTicket.setUpdatedAt(LocalDateTime.now());

        return eventTicketRepositoryPort.save(eventTicket);
    }
}
