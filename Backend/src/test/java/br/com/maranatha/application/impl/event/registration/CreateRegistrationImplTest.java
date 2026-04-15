package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationCommand;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateRegistrationImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;
    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;
    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private CreateRegistrationImpl useCase;

    @Test
    @DisplayName("Should create registration successfully")
    void shouldCreateRegistrationSuccessfully() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        CreateRegistrationCommand command = new CreateRegistrationCommand(eventId, ticketId, userId, null);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.existsByUserIdAndEventId(userId, eventId)).thenReturn(false);
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        Registration result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(eventId, result.getEventId());
        assertEquals(userId, result.getUserId());
        assertEquals(ticketId, result.getTicketId());
        assertEquals(BigDecimal.TEN, result.getPricePaid());
        assertEquals(PaymentStatus.PENDING, result.getStatus());
        assertEquals(51, ticket.getQuantitySold());
        
        verify(eventTicketRepositoryPort).save(ticket);
        verify(registrationRepositoryPort).save(any(Registration.class));
    }

    @Test
    @DisplayName("Should create registration successfully with valid access code")
    void shouldCreateRegistrationWithAccessCodeSuccessfully() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        String accessCode = "SECRET123";
        CreateRegistrationCommand command = new CreateRegistrationCommand(eventId, ticketId, userId, accessCode);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);
        ticket.setRequiresAccessCode(true);
        ticket.setAccessCode(accessCode);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.existsByUserIdAndEventId(userId, eventId)).thenReturn(false);
        when(registrationRepositoryPort.save(any(Registration.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        Registration result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        verify(registrationRepositoryPort).save(any(Registration.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event not found")
    void shouldThrowExceptionWhenEventNotFound() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        CreateRegistrationCommand command = new CreateRegistrationCommand(eventId, UUID.randomUUID(), UUID.randomUUID(), null);
        when(eventRepositoryPort.existsById(eventId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        CreateRegistrationCommand command = new CreateRegistrationCommand(eventId, UUID.randomUUID(), userId, null);
        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.existsById(userId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when user already registered")
    void shouldThrowExceptionWhenAlreadyRegistered() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        CreateRegistrationCommand command = new CreateRegistrationCommand(eventId, ticketId, userId, null);
        
        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(new EventTicket()));
        when(registrationRepositoryPort.existsByUserIdAndEventId(userId, eventId)).thenReturn(true);

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when ticket is inactive")
    void shouldThrowExceptionWhenTicketInactive() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        CreateRegistrationCommand command = new CreateRegistrationCommand(eventId, ticketId, userId, null);

        EventTicket ticket = new EventTicket();
        ticket.setActive(false);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.existsByUserIdAndEventId(userId, eventId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when ticket is sold out")
    void shouldThrowExceptionWhenSoldOut() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        CreateRegistrationCommand command = new CreateRegistrationCommand(eventId, ticketId, userId, null);

        EventTicket ticket = new EventTicket();
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(100);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.existsByUserIdAndEventId(userId, eventId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when access code is invalid")
    void shouldThrowExceptionWhenInvalidAccessCode() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        CreateRegistrationCommand command = new CreateRegistrationCommand(eventId, ticketId, userId, "WRONG");

        EventTicket ticket = new EventTicket();
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);
        ticket.setRequiresAccessCode(true);
        ticket.setAccessCode("SECRET");

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.existsByUserIdAndEventId(userId, eventId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when concurrent duplicate registration violates unique constraint")
    void shouldThrowExceptionWhenUniqueConstraintIsViolated() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        CreateRegistrationCommand command = new CreateRegistrationCommand(eventId, ticketId, userId, null);

        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);
        ticket.setPrice(BigDecimal.TEN);
        ticket.setActive(true);
        ticket.setQuantityTotal(100);
        ticket.setQuantitySold(50);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventIdForUpdate(ticketId, eventId)).thenReturn(Optional.of(ticket));
        when(registrationRepositoryPort.existsByUserIdAndEventId(userId, eventId)).thenReturn(false);
        when(registrationRepositoryPort.save(any(Registration.class)))
                .thenThrow(new DataIntegrityViolationException("uk_registrations_user_event"));

        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
    }
}
