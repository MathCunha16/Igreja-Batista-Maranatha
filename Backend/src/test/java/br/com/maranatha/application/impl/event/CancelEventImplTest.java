package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Event;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CancelEventImplTest {

    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;

    @Mock
    private BillingRepositoryPort billingRepositoryPort;

    @InjectMocks
    private CancelEventImpl cancelEventUseCase;

    private UUID eventId;
    private Event event;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID();
        event = new Event();
        event.setId(eventId);
        event.setActive(true);
        event.setUpdatedAt(LocalDateTime.now().minusDays(1));
    }

    @Test
    void shouldCancelEventAndUpdatePaidAndPendingRegistrations() {
        Registration paidRegistration = createRegistration(BillingStatus.PAID);
        Registration pendingRegistration = createRegistration(BillingStatus.PENDING);
        Billing billing = createBilling(paidRegistration.getId(), BillingStatus.PAID);

        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(registrationRepositoryPort.findAllByEventId(eventId)).thenReturn(List.of(paidRegistration, pendingRegistration));
        when(billingRepositoryPort.findByRegistrationId(paidRegistration.getId())).thenReturn(Optional.of(billing));

        cancelEventUseCase.execute(eventId);

        assertFalse(event.isActive());
        org.junit.jupiter.api.Assertions.assertEquals(BillingStatus.REFUND_REQUESTED, paidRegistration.getStatus());
        org.junit.jupiter.api.Assertions.assertEquals(BillingStatus.CANCELED, pendingRegistration.getStatus());
        org.junit.jupiter.api.Assertions.assertEquals(BillingStatus.REFUND_REQUESTED, billing.getStatus());
        verify(billingRepositoryPort).save(billing);
        verify(registrationRepositoryPort).saveAll(List.of(paidRegistration, pendingRegistration));
        verify(eventTicketRepositoryPort).deactivateAllByEventId(eventId);
        verify(eventRepositoryPort).save(event);
    }

    @Test
    void shouldThrowExceptionWhenEventAlreadyCanceled() {
        event.setActive(false);
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));

        assertThrows(BusinessRuleException.class, () -> cancelEventUseCase.execute(eventId));

        verify(registrationRepositoryPort, never()).findAllByEventId(any());
        verify(eventTicketRepositoryPort, never()).deactivateAllByEventId(any());
        verify(eventRepositoryPort, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenEventNotFound() {
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cancelEventUseCase.execute(eventId));

        verify(registrationRepositoryPort, never()).findAllByEventId(any());
        verify(eventTicketRepositoryPort, never()).deactivateAllByEventId(any());
        verify(eventRepositoryPort, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenBillingIsMissingForPaidRegistration() {
        Registration paidRegistration = createRegistration(BillingStatus.PAID);

        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(registrationRepositoryPort.findAllByEventId(eventId)).thenReturn(List.of(paidRegistration));
        when(billingRepositoryPort.findByRegistrationId(paidRegistration.getId())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cancelEventUseCase.execute(eventId));

        verify(eventTicketRepositoryPort, never()).deactivateAllByEventId(any());
        verify(eventRepositoryPort, never()).save(any());
    }

    @Test
    void shouldCancelEventWithFreeRegistration() {
        Registration freeRegistration = createRegistration(BillingStatus.PAID);
        freeRegistration.setPricePaid(java.math.BigDecimal.ZERO); // Free registration

        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(registrationRepositoryPort.findAllByEventId(eventId)).thenReturn(List.of(freeRegistration));

        cancelEventUseCase.execute(eventId);

        assertFalse(event.isActive());
        org.junit.jupiter.api.Assertions.assertEquals(BillingStatus.CANCELED, freeRegistration.getStatus());
        verify(billingRepositoryPort, never()).findByRegistrationId(any());
        verify(registrationRepositoryPort).saveAll(List.of(freeRegistration));
        verify(eventTicketRepositoryPort).deactivateAllByEventId(eventId);
        verify(eventRepositoryPort).save(event);
    }

    private Registration createRegistration(BillingStatus status) {
        Registration registration = new Registration();
        registration.setId(UUID.randomUUID());
        registration.setStatus(status);
        registration.setPricePaid(java.math.BigDecimal.valueOf(100));
        return registration;
    }

    private Billing createBilling(UUID registrationId, BillingStatus status) {
        Billing billing = new Billing();
        billing.setId(UUID.randomUUID());
        billing.setRegistrationId(registrationId);
        billing.setStatus(status);
        return billing;
    }
}
