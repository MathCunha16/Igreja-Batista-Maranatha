package br.com.maranatha.application.impl.event.ticket;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.ticket.UpdateEventTicketCommand;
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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateEventTicketImplTest {

    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @InjectMocks
    private UpdateEventTicketImpl useCase;

    @Test
    @DisplayName("Should update event ticket successfully")
    void shouldUpdateEventTicketSuccessfully() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UpdateEventTicketCommand command = new UpdateEventTicketCommand(
                ticketId,
                eventId,
                "Lote Atualizado",
                "Nova Descrição",
                new BigDecimal("60.00"),
                150,
                false,
                null
        );

        EventTicket existingTicket = new EventTicket();
        existingTicket.setId(ticketId);
        existingTicket.setEventId(eventId);
        existingTicket.setQuantitySold(10);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventId(ticketId, eventId)).thenReturn(Optional.of(existingTicket));
        when(eventTicketRepositoryPort.save(any(EventTicket.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        EventTicket result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(command.title(), result.getTitle());
        assertEquals(command.description(), result.getDescription());
        assertEquals(command.price(), result.getPrice());
        assertEquals(command.quantityTotal(), result.getQuantityTotal());
        assertNotNull(result.getUpdatedAt());

        verify(eventTicketRepositoryPort).save(existingTicket);
    }

    @Test
    @DisplayName("Should update access code with formatting and handle null access code")
    void shouldHandleAccessCodeUpdate() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UpdateEventTicketCommand command = new UpdateEventTicketCommand(
                ticketId,
                eventId,
                "Lote VIP",
                "Descrição",
                BigDecimal.ZERO,
                50,
                true,
                " novo_codigo "
        );

        EventTicket existingTicket = new EventTicket();
        existingTicket.setId(ticketId);
        existingTicket.setEventId(eventId);
        existingTicket.setAccessCode("ANTIGO");

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventId(ticketId, eventId)).thenReturn(Optional.of(existingTicket));
        when(eventTicketRepositoryPort.save(any(EventTicket.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        EventTicket result = useCase.execute(command);

        // ASSERT
        assertEquals("NOVO_CODIGO", result.getAccessCode());
        assertTrue(result.isRequiresAccessCode());

        // Test with null access code to clear it
        UpdateEventTicketCommand commandClear = new UpdateEventTicketCommand(
                ticketId,
                eventId,
                "Lote VIP",
                "Descrição",
                BigDecimal.ZERO,
                50,
                false,
                null
        );
        
        EventTicket resultClear = useCase.execute(commandClear);
        assertNull(resultClear.getAccessCode());
        assertFalse(resultClear.isRequiresAccessCode());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when reducing quantityTotal below quantitySold")
    void shouldThrowExceptionWhenReducingQuantityBelowSold() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UpdateEventTicketCommand command = new UpdateEventTicketCommand(
                ticketId,
                eventId,
                "Lote 1",
                "Descrição",
                BigDecimal.TEN,
                5, // Lower than 10
                false,
                null
        );

        EventTicket existingTicket = new EventTicket();
        existingTicket.setId(ticketId);
        existingTicket.setEventId(eventId);
        existingTicket.setQuantitySold(10);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventId(ticketId, eventId)).thenReturn(Optional.of(existingTicket));

        // ACT & ASSERT
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
        assertTrue(exception.getMessage().contains("tickets have already been sold"));
        
        verify(eventTicketRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when requiresAccessCode is true but code is blank")
    void shouldThrowExceptionWhenAccessCodeIsMissingOnUpdate() {
        // ARRANGE
        UpdateEventTicketCommand command = new UpdateEventTicketCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Lote VIP",
                "Descrição",
                BigDecimal.ZERO,
                50,
                true,
                ""
        );

        when(eventRepositoryPort.existsById(command.eventId())).thenReturn(true);

        // ACT & ASSERT
        assertThrows(BusinessRuleException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event does not exist")
    void shouldThrowExceptionWhenEventDoesNotExistOnUpdate() {
        // ARRANGE
        UpdateEventTicketCommand command = new UpdateEventTicketCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Title", "Desc", BigDecimal.TEN, 100, false, null
        );

        when(eventRepositoryPort.existsById(command.eventId())).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when ticket does not exist for the event")
    void shouldThrowExceptionWhenTicketDoesNotExistForEvent() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        UpdateEventTicketCommand command = new UpdateEventTicketCommand(
                ticketId,
                eventId,
                "Title", "Desc", BigDecimal.TEN, 100, false, null
        );

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventId(ticketId, eventId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
    }
}
