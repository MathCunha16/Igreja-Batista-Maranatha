package br.com.maranatha.application.impl.event.ticket;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.ticket.CreateEventTicketCommand;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateEventTicketImplTest {

    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @InjectMocks
    private CreateEventTicketImpl useCase;

    @Test
    @DisplayName("Should create event ticket successfully")
    void shouldCreateEventTicketSuccessfully() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        CreateEventTicketCommand command = new CreateEventTicketCommand(
                eventId,
                "Lote 1",
                "Descrição",
                new BigDecimal("50.00"),
                100,
                false,
                null
        );

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.save(any(EventTicket.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        EventTicket result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(command.eventId(), result.getEventId());
        assertEquals(command.title(), result.getTitle());
        assertEquals(command.price(), result.getPrice());
        assertEquals(command.quantityTotal(), result.getQuantityTotal());
        assertEquals(0, result.getQuantitySold());
        assertFalse(result.isRequiresAccessCode());
        assertTrue(result.isActive());
        assertNotNull(result.getCreatedAt());

        verify(eventRepositoryPort).existsById(eventId);
        verify(eventTicketRepositoryPort).save(any(EventTicket.class));
    }

    @Test
    @DisplayName("Should create event ticket with formatted access code")
    void shouldCreateEventTicketWithFormattedAccessCode() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        CreateEventTicketCommand command = new CreateEventTicketCommand(
                eventId,
                "Lote VIP",
                "Descrição",
                BigDecimal.ZERO,
                50,
                true,
                " convite2024 "
        );

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.save(any(EventTicket.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        EventTicket result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertTrue(result.isRequiresAccessCode());
        assertEquals("CONVITE2024", result.getAccessCode());
        
        verify(eventTicketRepositoryPort).save(any(EventTicket.class));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when requiresAccessCode is true but code is missing")
    void shouldThrowExceptionWhenAccessCodeIsMissing() {
        // ARRANGE
        CreateEventTicketCommand command = new CreateEventTicketCommand(
                UUID.randomUUID(),
                "Lote VIP",
                "Descrição",
                BigDecimal.ZERO,
                50,
                true,
                "   "
        );

        // ACT & ASSERT
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
        assertEquals("Access code is required when requiresAccessCode is true", exception.getMessage());
        
        verifyNoInteractions(eventRepositoryPort);
        verifyNoInteractions(eventTicketRepositoryPort);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event does not exist")
    void shouldThrowExceptionWhenEventDoesNotExist() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        CreateEventTicketCommand command = new CreateEventTicketCommand(
                eventId,
                "Lote 1",
                "Descrição",
                new BigDecimal("50.00"),
                100,
                false,
                null
        );

        when(eventRepositoryPort.existsById(eventId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
        
        verify(eventRepositoryPort).existsById(eventId);
        verifyNoInteractions(eventTicketRepositoryPort);
    }
}
