package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.GetSpecificEventOutput;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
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

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;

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

        UUID albumId = UUID.randomUUID();
        br.com.maranatha.domain.model.Album expectedAlbum = new br.com.maranatha.domain.model.Album();
        expectedAlbum.setId(albumId);
        expectedAlbum.setEventId(id);

        when(eventRepositoryPort.findById(id)).thenReturn(Optional.of(event));
        when(albumRepositoryPort.findByEventId(id)).thenReturn(Optional.of(expectedAlbum));

        // ACT
        GetSpecificEventOutput result = useCase.execute(id);

        // ASSERT
        assertNotNull(result);
        assertEquals(id, result.event().getId());
        assertEquals("Test Event", result.event().getTitle());
        assertEquals(albumId, result.linkedAlbumId());
        verify(eventRepositoryPort).findById(id);
        verify(albumRepositoryPort).findByEventId(id);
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
        verify(albumRepositoryPort, never()).findByEventId(any());
    }
}
