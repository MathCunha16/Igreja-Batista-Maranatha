package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.UpdateEventStatusCommand;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.domain.model.Event;
import org.junit.jupiter.api.BeforeEach;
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
class UpdateEventStatusImplTest {

    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @InjectMocks
    private UpdateEventStatusImpl updateEventStatusUseCase;

    private UUID eventId;
    private Event event;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID();
        event = new Event();
        event.setId(eventId);
        event.setActive(true);
    }

    @Test
    void shouldUpdateStatusSuccessfully() {
        // Arrange
        UpdateEventStatusCommand command = new UpdateEventStatusCommand(eventId, false);
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(eventRepositoryPort.save(any(Event.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Event result = updateEventStatusUseCase.execute(command);

        // Assert
        assertFalse(result.isActive());
        assertNotNull(result.getUpdatedAt());
        verify(eventRepositoryPort).save(event);
    }

    @Test
    void shouldThrowExceptionWhenEventNotFound() {
        // Arrange
        UpdateEventStatusCommand command = new UpdateEventStatusCommand(eventId, false);
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> updateEventStatusUseCase.execute(command));
        verify(eventRepositoryPort, never()).save(any());
    }
}
