package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.CancelRegistrationCommand;
import br.com.maranatha.application.port.in.event.registration.CancelRegistrationUseCase;
import br.com.maranatha.application.port.out.external.billing.BillingPort;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Event;
import br.com.maranatha.domain.model.EventTicket;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class CancelRegistrationImpl implements CancelRegistrationUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final BillingRepositoryPort billingRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;
    private final EventTicketRepositoryPort eventTicketRepositoryPort;
    private final BillingPort billingPort;
    private final ApplicationEventPublisher applicationEventPublisher;

    public CancelRegistrationImpl(RegistrationRepositoryPort registrationRepositoryPort, BillingRepositoryPort billingRepositoryPort, EventRepositoryPort eventRepositoryPort, EventTicketRepositoryPort eventTicketRepositoryPort, BillingPort billingPort, ApplicationEventPublisher applicationEventPublisher) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.billingRepositoryPort = billingRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
        this.eventTicketRepositoryPort = eventTicketRepositoryPort;
        this.billingPort = billingPort;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    @Transactional
    public Registration execute(CancelRegistrationCommand command) {

        Registration registration;

        if (!command.isAdmin()) {
            registration = registrationRepositoryPort.findByIdAndUserId(command.registrationId(), command.requesterId())
                    .orElseThrow(() -> new ResourceNotFoundException("Registration", command.registrationId()));
        } else {
            registration = registrationRepositoryPort.findById(command.registrationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Registration", command.registrationId()));
        }

        if (registration.hasCheckedIn()){
            throw new BusinessRuleException("Cannot cancel registration with check-in");
        }

        Event event = eventRepositoryPort.findById(registration.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event", registration.getEventId()));

        EventTicket ticket = eventTicketRepositoryPort.findById(registration.getTicketId())
                .orElseThrow(() -> new ResourceNotFoundException("EventTicket", registration.getTicketId()));

        LocalDateTime cancelDeadLine = event.getStartDate().minusHours(48);

        if (LocalDateTime.now().isAfter(cancelDeadLine)) {
            throw new BusinessRuleException("Cannot cancel registration after 48 hours of event start");
        }

        boolean isPaidRegistration = registration.getPricePaid() != null && registration.getPricePaid().compareTo(java.math.BigDecimal.ZERO) > 0;

        if (isPaidRegistration) {
            Billing billing = billingRepositoryPort.findByRegistrationId(command.registrationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Billing", command.registrationId()));

            if (billing.getStatus().equals(BillingStatus.PAID)) {
                handleRefund(billing);
            } else if (billing.getStatus().equals(BillingStatus.PENDING)) {
                handleCancellation(billing);
            } else {
                throw new BusinessRuleException("Cannot cancel a registration with billing status: " + billing.getStatus());
            }

            billingRepositoryPort.save(billing);
            registration.changeStatusTo(billing.getStatus());
        } else {
            registration.cancelFreeRegistration();
        }

        ticket.restoreTicket();
        ticket.setUpdatedAt(LocalDateTime.now());
        eventTicketRepositoryPort.save(ticket);

        return registrationRepositoryPort.save(registration);
    }

    private void handleRefund(Billing billing) {
        applicationEventPublisher.publishEvent(billing.getId());
        billing.changeStatusTo(BillingStatus.REFUND_REQUESTED);
    }

    private void handleCancellation(Billing billing) {
        try {
            billingPort.deleteBilling(billing.getExternalTransactionId());
        } catch (Exception e) {
            // For pending, we still cancel locally to block payment.
        }
        billing.changeStatusTo(BillingStatus.CANCELED);
    }
}
