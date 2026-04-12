package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.UpdateEventCommand;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.application.utils.SlugGeneratorUtil;
import br.com.maranatha.domain.model.Event;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateEventImplTest {

    @Mock
    private EventRepositoryPort eventRepositoryPort;
    @Mock
    private FileStoragePort fileStoragePort;
    @Mock
    private FileStorageUtil fileStorageUtil;
    @Mock
    private SlugGeneratorUtil slugGeneratorUtil;

    @InjectMocks
    private UpdateEventImpl updateEventUseCase;

    private UUID eventId;
    private Event event;
    private UpdateEventCommand command;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID();
        event = new Event();
        event.setId(eventId);
        event.setTitle("Old Title");
        event.setBannerUrl("http://minio/events/old.jpg");

        command = new UpdateEventCommand(
                eventId,
                "New Title",
                "New Description",
                "New Location",
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2),
                null,
                null,
                null
        );
    }

    @Test
    void shouldUpdateEventBasicInfoSuccessfully() {
        // Arrange
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(slugGeneratorUtil.generateSlug(anyString())).thenReturn("new-title");
        when(eventRepositoryPort.existsBySlug("new-title")).thenReturn(false);
        when(eventRepositoryPort.save(any(Event.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Event result = updateEventUseCase.execute(command);

        // Assert
        assertEquals("New Title", result.getTitle());
        assertEquals("new-title", result.getSlug());
        verify(eventRepositoryPort).save(event);
        verify(fileStoragePort, never()).upload(any(), any(), any());
    }

    @Test
    void shouldUpdateImageAndDeletesOldOneSuccessfully() {
        // Arrange
        InputStream inputStream = mock(InputStream.class);
        UpdateEventCommand commandWithImage = new UpdateEventCommand(
                eventId, "Old Title", "Desc", "Loc", LocalDateTime.now(), null,
                inputStream, "image/jpeg", "new.jpg"
        );

        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(fileStorageUtil.extractFileKeyFromUrl(anyString())).thenReturn("events/old.jpg");
        when(fileStorageUtil.isAllowedImage(anyString(), anyString())).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(anyString(), anyString(), anyString())).thenReturn("events/new.jpg");
        when(fileStorageUtil.buildPublicUrl("events/new.jpg")).thenReturn("http://minio/events/new.jpg");
        when(eventRepositoryPort.save(any(Event.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Event result = updateEventUseCase.execute(commandWithImage);

        // Assert
        assertEquals("http://minio/events/new.jpg", result.getBannerUrl());
        verify(fileStoragePort).upload("events/new.jpg", inputStream, "image/jpeg");
        verify(fileStorageUtil).deleteSilently(fileStoragePort, "events/old.jpg");
    }

    @Test
    void shouldNotUpdateSlugIfTitleIsSame() {
        // Arrange
        UpdateEventCommand commandSameTitle = new UpdateEventCommand(
                eventId, "Old Title", "New Desc", "Loc", LocalDateTime.now(), null,
                null, null, null
        );
        event.setSlug("old-title");
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(eventRepositoryPort.save(any(Event.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Event result = updateEventUseCase.execute(commandSameTitle);

        // Assert
        assertEquals("old-title", result.getSlug());
        verify(slugGeneratorUtil, never()).generateSlug(anyString());
    }

    @Test
    void shouldNotIncrementSlugWhenNewTitleGeneratesSameSlugAsCurrentEvent() {
        // Arrange — title changes in text but generates the same slug (e.g., punctuation-only change)
        event.setSlug("old-title");
        UpdateEventCommand commandSameSlug = new UpdateEventCommand(
                eventId, "Old Title!", "Desc", "Loc", LocalDateTime.now(), null,
                null, null, null
        );

        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(slugGeneratorUtil.generateSlug("Old Title!")).thenReturn("old-title");
        when(eventRepositoryPort.save(any(Event.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Event result = updateEventUseCase.execute(commandSameSlug);

        // Assert — slug must remain "old-title", not become "old-title-1"
        assertEquals("old-title", result.getSlug());
        verify(eventRepositoryPort, never()).existsBySlug("old-title");
    }

    @Test
    void shouldThrowExceptionWhenEventNotFound() {
        // Arrange
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> updateEventUseCase.execute(command));
    }
}
