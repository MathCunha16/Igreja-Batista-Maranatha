package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.UpdateRegistrationStatusCommand;
import br.com.maranatha.application.port.in.event.registration.UpdateRegistrationStatusUseCase;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.transaction.annotation.Transactional;

public class UpdateRegistrationStatusImpl implements UpdateRegistrationStatusUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final EventTicketRepositoryPort eventTicketRepositoryPort;

    public UpdateRegistrationStatusImpl(RegistrationRepositoryPort registrationRepositoryPort, EventTicketRepositoryPort eventTicketRepositoryPort) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.eventTicketRepositoryPort = eventTicketRepositoryPort;
    }

    @Override
    @Transactional
    public Registration execute(UpdateRegistrationStatusCommand command) {

        Registration registration = registrationRepositoryPort.findById(command.registrationId())
                .orElseThrow(() -> new ResourceNotFoundException("Registration", command.registrationId()));

        BillingStatus oldStatus = registration.getStatus();
        registration.changeStatusTo(command.newStatus());

        if (isCancellation(command.newStatus()) && !isCancellation(oldStatus)) {
            EventTicket ticket = eventTicketRepositoryPort.findById(registration.getTicketId())
                    .orElseThrow(() -> new ResourceNotFoundException("EventTicket", registration.getTicketId()));
            ticket.restoreTicket();
            eventTicketRepositoryPort.save(ticket);
        }

        return registrationRepositoryPort.save(registration);
    }

    private boolean isCancellation(BillingStatus status) {
        return status == BillingStatus.CANCELED || status == BillingStatus.REFUNDED;
    }
}
