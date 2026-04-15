package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.UpdateRegistrationStatusCommand;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateRegistrationStatusImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;
    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;

    @InjectMocks
    private UpdateRegistrationStatusImpl useCase;

    @Test
    @DisplayName("Should update status to PAID successfully")
    void shouldUpdateStatusToPaidSuccessfully() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        Registration registration = new Registration();
        registration.setId(regId);
        registration.setStatus(PaymentStatus.PENDING);

        UpdateRegistrationStatusCommand command = new UpdateRegistrationStatusCommand(regId, PaymentStatus.PAID);

        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        Registration result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(PaymentStatus.PAID, result.getStatus());
        verify(registrationRepositoryPort).save(registration);
        verifyNoInteractions(eventTicketRepositoryPort);
    }

    @Test
    @DisplayName("Should update status to CANCELED and restore ticket slot")
    void shouldUpdateStatusToCancelledAndRestoreTicket() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        Registration registration = new Registration();
        registration.setId(regId);
        registration.setTicketId(ticketId);
        registration.setStatus(PaymentStatus.PENDING); // From PENDING to CANCELED is valid

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setQuantitySold(10);

        UpdateRegistrationStatusCommand command = new UpdateRegistrationStatusCommand(regId, PaymentStatus.CANCELED);

        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));
        when(eventTicketRepositoryPort.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        Registration result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(PaymentStatus.CANCELED, result.getStatus());
        assertEquals(9, ticket.getQuantitySold());
        verify(eventTicketRepositoryPort).save(ticket);
        verify(registrationRepositoryPort).save(registration);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when ticket does not exist during cancellation flow")
    void shouldThrowExceptionWhenTicketIsMissingDuringCancellation() {
        UUID regId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        Registration registration = new Registration();
        registration.setId(regId);
        registration.setTicketId(ticketId);
        registration.setStatus(PaymentStatus.PENDING);

        UpdateRegistrationStatusCommand command = new UpdateRegistrationStatusCommand(regId, PaymentStatus.CANCELED);

        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));
        when(eventTicketRepositoryPort.findById(ticketId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
        verify(eventTicketRepositoryPort, never()).save(any());
        verify(registrationRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when registration not found")
    void shouldThrowExceptionWhenNotFound() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        UpdateRegistrationStatusCommand command = new UpdateRegistrationStatusCommand(regId, PaymentStatus.PAID);
        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException for invalid status transition")
    void shouldThrowExceptionForInvalidTransition() {
        // ARRANGE
        UUID regId = UUID.randomUUID();
        Registration registration = new Registration();
        registration.setId(regId);
        registration.setStatus(PaymentStatus.CANCELED); // Cannot transition from CANCELED to PAID

        UpdateRegistrationStatusCommand command = new UpdateRegistrationStatusCommand(regId, PaymentStatus.PAID);

        when(registrationRepositoryPort.findById(regId)).thenReturn(Optional.of(registration));

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
    }
}
