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
class GetEventBySlugImplTest {

    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;

    @InjectMocks
    private GetEventBySlugImpl useCase;

    @Test
    @DisplayName("Should return event when found by slug")
    void shouldReturnEventWhenFoundBySlug() {
        // ARRANGE
        String slug = "test-event";
        Event event = new Event();
        event.setSlug(slug);
        event.setTitle("Test Event");

        UUID albumId = UUID.randomUUID();
        br.com.maranatha.domain.model.Album expectedAlbum = new br.com.maranatha.domain.model.Album();
        expectedAlbum.setId(albumId);
        expectedAlbum.setEventId(event.getId());

        when(eventRepositoryPort.findBySlug(slug)).thenReturn(Optional.of(event));
        when(albumRepositoryPort.findByEventId(event.getId())).thenReturn(Optional.of(expectedAlbum));

        // ACT
        GetSpecificEventOutput result = useCase.execute(slug);

        // ASSERT
        assertNotNull(result);
        assertEquals(slug, result.event().getSlug());
        assertEquals("Test Event", result.event().getTitle());
        assertEquals(albumId, result.linkedAlbumId());
        verify(eventRepositoryPort).findBySlug(slug);
        verify(albumRepositoryPort).findByEventId(event.getId());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event not found by slug")
    void shouldThrowExceptionWhenNotFound() {
        // ARRANGE
        String slug = "non-existent-slug";
        when(eventRepositoryPort.findBySlug(slug)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(slug));
        verify(eventRepositoryPort).findBySlug(slug);
        verify(albumRepositoryPort, never()).findByEventId(any());
    }
}
