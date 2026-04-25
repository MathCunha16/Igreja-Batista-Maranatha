package br.com.maranatha.application.impl.event.ticket;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeactivateEventTicketImplTest {

    @Mock
    private EventTicketRepositoryPort eventTicketRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @InjectMocks
    private DeactivateEventTicketImpl useCase;

    @Test
    @DisplayName("Should deactivate event ticket successfully")
    void shouldDeactivateTicketSuccessfully() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.existsByIdAndEventId(ticketId, eventId)).thenReturn(true);

        // ACT
        useCase.execute(ticketId, eventId);

        // ASSERT
        verify(eventTicketRepositoryPort).deactivateById(ticketId);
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
        verify(eventTicketRepositoryPort, never()).deactivateById(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when ticket does not exist for the event")
    void shouldThrowExceptionWhenTicketDoesNotExistForEvent() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        UUID ticketId = UUID.randomUUID();

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(eventTicketRepositoryPort.existsByIdAndEventId(ticketId, eventId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(ticketId, eventId));
        verify(eventTicketRepositoryPort, never()).deactivateById(any());
    }
}
