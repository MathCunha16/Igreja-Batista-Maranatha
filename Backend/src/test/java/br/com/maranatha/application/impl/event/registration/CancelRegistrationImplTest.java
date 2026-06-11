package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.CancelRegistrationCommand;
import br.com.maranatha.application.port.out.external.billing.BillingPort;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Event;
import br.com.maranatha.domain.model.EventTicket;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.BillingMethod;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CancelRegistrationImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;
    @Mock
    private BillingRepositoryPort billingRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;
    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;
    @Mock
    private BillingPort billingPort;
    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private CancelRegistrationImpl useCase;

    @Test
    @DisplayName("Should request refund when canceling paid registration")
    void shouldRequestRefundWhenCancelingPaidRegistration() {
        UUID requesterId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        Registration registration = buildRegistration(registrationId, eventId, ticketId, requesterId, BillingStatus.PAID, null);
        Event event = buildEvent(eventId, LocalDateTime.now().plusDays(7));
        EventTicket ticket = buildTicket(ticketId, eventId, 3);
        Billing billing = buildBilling(registrationId, BillingStatus.PAID);
        CancelRegistrationCommand command = new CancelRegistrationCommand(requesterId, registrationId, false);

        when(registrationRepositoryPort.findByIdAndUserId(registrationId, requesterId)).thenReturn(Optional.of(registration));
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(eventTicketRepositoryPort.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(billingRepositoryPort.findByRegistrationId(registrationId)).thenReturn(Optional.of(billing));
        when(billingRepositoryPort.save(any(Billing.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(eventTicketRepositoryPort.save(any(EventTicket.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Registration result = useCase.execute(command);

        assertEquals(BillingStatus.REFUND_REQUESTED, result.getStatus());
        assertEquals(BillingStatus.REFUND_REQUESTED, billing.getStatus());
        assertEquals(2, ticket.getQuantitySold());
        verify(applicationEventPublisher).publishEvent(billing.getId());
        verify(billingPort, never()).deleteBilling(any());
    }

    @Test
    @DisplayName("Should cancel free registration successfully")
    void shouldCancelFreeRegistrationSuccessfully() {
        UUID requesterId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        Registration registration = buildRegistration(registrationId, eventId, ticketId, requesterId, BillingStatus.PAID, null);
        registration.setPricePaid(BigDecimal.ZERO); // Free ticket

        Event event = buildEvent(eventId, LocalDateTime.now().plusDays(7));
        EventTicket ticket = buildTicket(ticketId, eventId, 3);
        CancelRegistrationCommand command = new CancelRegistrationCommand(requesterId, registrationId, false);

        when(registrationRepositoryPort.findByIdAndUserId(registrationId, requesterId)).thenReturn(Optional.of(registration));
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(eventTicketRepositoryPort.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(eventTicketRepositoryPort.save(any(EventTicket.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Registration result = useCase.execute(command);

        assertEquals(BillingStatus.CANCELED, result.getStatus());
        assertEquals(2, ticket.getQuantitySold());
        verify(billingRepositoryPort, never()).findByRegistrationId(any());
        verify(billingRepositoryPort, never()).save(any());
        verify(applicationEventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when canceling checked-in registration")
    void shouldThrowBusinessRuleExceptionWhenCancelingCheckedInRegistration() {
        UUID requesterId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        Registration registration = buildRegistration(
                registrationId,
                eventId,
                ticketId,
                requesterId,
                BillingStatus.PAID,
                LocalDateTime.now().minusHours(1)
        );
        CancelRegistrationCommand command = new CancelRegistrationCommand(requesterId, registrationId, false);

        when(registrationRepositoryPort.findByIdAndUserId(registrationId, requesterId)).thenReturn(Optional.of(registration));

        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));

        verify(eventRepositoryPort, never()).findById(any());
        verify(eventTicketRepositoryPort, never()).findById(any());
        verify(billingRepositoryPort, never()).findByRegistrationId(any());
        verify(registrationRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when canceling after deadline")
    void shouldThrowBusinessRuleExceptionWhenCancelingAfterDeadline() {
        UUID requesterId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        Registration registration = buildRegistration(registrationId, eventId, ticketId, requesterId, BillingStatus.PENDING, null);
        Event event = buildEvent(eventId, LocalDateTime.now().plusHours(24));
        EventTicket ticket = buildTicket(ticketId, eventId, 1);
        CancelRegistrationCommand command = new CancelRegistrationCommand(requesterId, registrationId, false);

        when(registrationRepositoryPort.findByIdAndUserId(registrationId, requesterId)).thenReturn(Optional.of(registration));
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(eventTicketRepositoryPort.findById(ticketId)).thenReturn(Optional.of(ticket));

        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));

        verify(billingRepositoryPort, never()).findByRegistrationId(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when registration does not exist")
    void shouldThrowResourceNotFoundExceptionWhenRegistrationDoesNotExist() {
        UUID requesterId = UUID.randomUUID();
        UUID registrationId = UUID.randomUUID();
        CancelRegistrationCommand command = new CancelRegistrationCommand(requesterId, registrationId, false);

        when(registrationRepositoryPort.findByIdAndUserId(registrationId, requesterId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
    }

    private Registration buildRegistration(UUID registrationId, UUID eventId, UUID ticketId, UUID userId, BillingStatus status, LocalDateTime checkInTime) {
        Registration registration = new Registration();
        registration.setId(registrationId);
        registration.setEventId(eventId);
        registration.setTicketId(ticketId);
        registration.setUserId(userId);
        registration.setPricePaid(BigDecimal.valueOf(100));
        registration.setStatus(status);
        registration.setCheckInTime(checkInTime);
        return registration;
    }

    private Event buildEvent(UUID eventId, LocalDateTime startDate) {
        Event event = new Event();
        event.setId(eventId);
        event.setStartDate(startDate);
        return event;
    }

    private EventTicket buildTicket(UUID ticketId, UUID eventId, int quantitySold) {
        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setQuantitySold(quantitySold);
        return ticket;
    }

    private Billing buildBilling(UUID registrationId, BillingStatus status) {
        Billing billing = new Billing();
        billing.setId(UUID.randomUUID());
        billing.setRegistrationId(registrationId);
        billing.setExternalTransactionId("ext-123");
        billing.setBillingMethod(BillingMethod.PIX);
        billing.setAmount(BigDecimal.valueOf(100));
        billing.setStatus(status);
        billing.setDueDate(LocalDate.now().plusDays(1));
        return billing;
    }
}
