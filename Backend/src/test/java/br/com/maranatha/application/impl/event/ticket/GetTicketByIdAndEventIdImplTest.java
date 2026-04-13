package br.com.maranatha.application.impl.event.ticket;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetTicketByIdAndEventIdImplTest {

    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @InjectMocks
    private GetTicketByIdAndEventIdImpl useCase;

    @Test
    @DisplayName("Should return ticket by ID and Event ID successfully")
    void shouldReturnTicketSuccessfully() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();
        EventTicket ticket = new EventTicket();
        ticket.setId(ticketId);
        ticket.setEventId(eventId);

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventId(ticketId, eventId)).thenReturn(Optional.of(ticket));

        // ACT
        EventTicket result = useCase.execute(ticketId, eventId);

        // ASSERT
        assertNotNull(result);
        assertEquals(ticketId, result.getId());
        assertEquals(eventId, result.getEventId());
        
        verify(eventRepositoryPort).existsById(eventId);
        verify(eventTicketRepositoryPort).findByIdAndEventId(ticketId, eventId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event does not exist")
    void shouldThrowExceptionWhenEventDoesNotExist() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        when(eventRepositoryPort.existsById(eventId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(ticketId, eventId));
        
        verify(eventRepositoryPort).existsById(eventId);
        verifyNoInteractions(eventTicketRepositoryPort);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when ticket does not exist for the event")
    void shouldThrowExceptionWhenTicketDoesNotExistForEvent() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.findByIdAndEventId(ticketId, eventId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(ticketId, eventId));
        
        verify(eventTicketRepositoryPort).findByIdAndEventId(ticketId, eventId);
    }
}
