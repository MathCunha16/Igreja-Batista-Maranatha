package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationCommand;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.PaymentStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreateRegistrationImpl implements CreateRegistrationUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final EventTicketRepositoryPort eventTicketRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    public CreateRegistrationImpl(RegistrationRepositoryPort registrationRepositoryPort, EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort, UserRepositoryPort userRepositoryPort) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.eventTicketRepositoryPort = eventTicketRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    @Transactional
    public Registration execute(CreateRegistrationCommand command) {

        if (!eventRepositoryPort.existsById(command.eventId())) {
            throw new ResourceNotFoundException("Event", command.eventId());
        }

        if (!userRepositoryPort.existsById(command.userId())) {
            throw new ResourceNotFoundException("User", command.userId());
        }

        EventTicket ticket = eventTicketRepositoryPort.findByIdAndEventIdForUpdate(command.ticketId(), command.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event Ticket", command.ticketId()));

        if (registrationRepositoryPort.existsByUserIdAndEventId(command.userId(), command.eventId())) {
            throw new BusinessRuleException("User is already registered for this event");
        }

        if (!ticket.isActive()) {
            throw new BusinessRuleException("This ticket is no longer active");
        }

        if (ticket.getQuantitySold() >= ticket.getQuantityTotal()) {
            throw new BusinessRuleException("This ticket is sold out");
        }

        if (ticket.isRequiresAccessCode() &&
                (command.accessCode() == null ||
                        !ticket.getAccessCode().equalsIgnoreCase(command.accessCode().trim()))) {
            throw new BusinessRuleException("Invalid or missing access code for this ticket type");
        }

        ticket.setQuantitySold(ticket.getQuantitySold() + 1);
        eventTicketRepositoryPort.save(ticket);

        Registration registration = new Registration();
        registration.setId(UUID.randomUUID());
        registration.setEventId(command.eventId());
        registration.setTicketId(command.ticketId());
        registration.setUserId(command.userId());
        registration.setPricePaid(ticket.getPrice());
        registration.changeStatusTo(PaymentStatus.PENDING);
        registration.setCreatedAt(LocalDateTime.now());

        try {
            return registrationRepositoryPort.save(registration);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessRuleException("User is already registered for this event");
        }
    }
}
