package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.CancelEventUseCase;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Event;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class CancelEventImpl implements CancelEventUseCase {

    private final EventRepositoryPort eventRepositoryPort;
    private final EventTicketRepositoryPort eventTicketRepositoryPort;
    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final BillingRepositoryPort billingRepositoryPort;

    public CancelEventImpl(EventRepositoryPort eventRepositoryPort, EventTicketRepositoryPort eventTicketRepositoryPort, RegistrationRepositoryPort registrationRepositoryPort, BillingRepositoryPort billingRepositoryPort) {
        this.eventRepositoryPort = eventRepositoryPort;
        this.eventTicketRepositoryPort = eventTicketRepositoryPort;
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.billingRepositoryPort = billingRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(UUID eventId) {
        Event event = eventRepositoryPort.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));

        if(!event.isActive()){
            throw new BusinessRuleException("Event already canceled");
        }

        event.setActive(false);
        event.setUpdatedAt(LocalDateTime.now());

        List<Registration> registrations = registrationRepositoryPort.findAllByEventId(eventId);
        for (Registration registrationItem : registrations) {
            if (registrationItem.getStatus().equals(BillingStatus.PAID)) {
                boolean isPaidRegistration = registrationItem.getPricePaid() != null && registrationItem.getPricePaid().compareTo(java.math.BigDecimal.ZERO) > 0;

                if (isPaidRegistration) {
                    registrationItem.changeStatusTo(BillingStatus.REFUND_REQUESTED);
                    Billing billing = billingRepositoryPort.findByRegistrationId(registrationItem.getId())
                            .orElseThrow(() -> new ResourceNotFoundException("Billing", registrationItem.getId()));
                    billing.changeStatusTo(BillingStatus.REFUND_REQUESTED);
                    billingRepositoryPort.save(billing);
                } else {
                    registrationItem.cancelFreeRegistration();
                }
            } else if (registrationItem.getStatus().equals(BillingStatus.PENDING)) {
                registrationItem.changeStatusTo(BillingStatus.CANCELED);
            }
        }

        registrationRepositoryPort.saveAll(registrations);
        eventTicketRepositoryPort.deactivateAllByEventId(eventId);
        eventRepositoryPort.save(event);
    }
}
