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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetEventBySlugImplTest {

    @Mock
    private EventRepositoryPort eventRepositoryPort;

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

        when(eventRepositoryPort.findBySlug(slug)).thenReturn(Optional.of(event));

        // ACT
        Event result = useCase.execute(slug);

        // ASSERT
        assertNotNull(result);
        assertEquals(slug, result.getSlug());
        assertEquals("Test Event", result.getTitle());
        verify(eventRepositoryPort).findBySlug(slug);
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
    }
}
