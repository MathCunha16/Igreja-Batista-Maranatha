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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetAllTicketsByEventImplTest {

    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @InjectMocks
    private GetAllTicketsByEventImpl useCase;

    @Test
    @DisplayName("Should return page of tickets for an event successfully")
    void shouldReturnPageOfTicketsSuccessfully() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        int page = 0;
        int size = 10;
        EventTicket ticket = new EventTicket();
        ticket.setEventId(eventId);
        Page<EventTicket> expectedPage = new PageImpl<>(List.of(ticket));

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.findAllByEventId(eventId, page, size)).thenReturn(expectedPage);

        // ACT
        Page<EventTicket> result = useCase.execute(eventId, page, size);

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(eventId, result.getContent().getFirst().getEventId());
        
        verify(eventRepositoryPort).existsById(eventId);
        verify(eventTicketRepositoryPort).findAllByEventId(eventId, page, size);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event does not exist")
    void shouldThrowExceptionWhenEventDoesNotExist() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        
        when(eventRepositoryPort.existsById(eventId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(eventId, 0, 10));
        
        verify(eventRepositoryPort).existsById(eventId);
        verifyNoInteractions(eventTicketRepositoryPort);
    }
}
