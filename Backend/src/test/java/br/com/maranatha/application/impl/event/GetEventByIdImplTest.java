package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.domain.model.Event;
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
class GetEventByIdImplTest {

    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @InjectMocks
    private GetEventByIdImpl useCase;

    @Test
    @DisplayName("Should return event when found by ID")
    void shouldReturnEventWhenFoundById() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        Event event = new Event();
        event.setId(id);
        event.setTitle("Test Event");

        when(eventRepositoryPort.findById(id)).thenReturn(Optional.of(event));

        // ACT
        Event result = useCase.execute(id);

        // ASSERT
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("Test Event", result.getTitle());
        verify(eventRepositoryPort).findById(id);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event not found by ID")
    void shouldThrowExceptionWhenNotFound() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        when(eventRepositoryPort.findById(id)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(id));
        verify(eventRepositoryPort).findById(id);
    }
}
