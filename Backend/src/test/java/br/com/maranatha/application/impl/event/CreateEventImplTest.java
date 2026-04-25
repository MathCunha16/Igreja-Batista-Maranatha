package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.port.in.event.CreateEventCommand;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.application.utils.SlugGeneratorUtil;
import br.com.maranatha.domain.model.Event;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.InputStream;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateEventImplTest {

    @Mock
    private EventRepositoryPort eventRepositoryPort;
    @Mock
    private FileStoragePort fileStoragePort;
    @Mock
    private FileStorageUtil fileStorageUtil;
    @Mock
    private SlugGeneratorUtil slugGeneratorUtil;

    @InjectMocks
    private CreateEventImpl useCase;

    @Test
    @DisplayName("Should create event successfully with unique slug")
    void shouldCreateEventSuccessfully() {
        // ARRANGE
        CreateEventCommand command = createValidCommand();
        String initialSlug = "test-event";
        String publicUrl = "http://storage/events/unique.jpg";

        when(fileStorageUtil.isAllowedImage(anyString(), anyString())).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(anyString(), anyString(), anyString())).thenReturn("events/unique.jpg");
        when(fileStorageUtil.buildPublicUrl(anyString())).thenReturn(publicUrl);
        when(slugGeneratorUtil.generateSlug(anyString())).thenReturn(initialSlug);
        when(eventRepositoryPort.existsBySlug(initialSlug)).thenReturn(false);
        when(eventRepositoryPort.save(any(Event.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        Event result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(command.title(), result.getTitle());
        assertEquals(initialSlug, result.getSlug());
        assertEquals(publicUrl, result.getBannerUrl());
        assertTrue(result.isActive());
        verify(fileStoragePort).upload(anyString(), any(InputStream.class), anyString());
        verify(eventRepositoryPort).save(any(Event.class));
    }

    @Test
    @DisplayName("Should generate unique slug if initial slug exists")
    void shouldHandleSlugConflict() {
        // ARRANGE
        CreateEventCommand command = createValidCommand();
        String baseSlug = "test-event";
        String secondSlug = "test-event-1";

        when(fileStorageUtil.isAllowedImage(anyString(), anyString())).thenReturn(true);
        when(slugGeneratorUtil.generateSlug(command.title())).thenReturn(baseSlug);
        
        when(eventRepositoryPort.existsBySlug(baseSlug)).thenReturn(true);
        when(eventRepositoryPort.existsBySlug(secondSlug)).thenReturn(false);
        when(eventRepositoryPort.save(any(Event.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        Event result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(secondSlug, result.getSlug());
        verify(eventRepositoryPort, times(2)).existsBySlug(anyString());
    }

    @Test
    @DisplayName("Should create event without banner image when photoInputStream is null")
    void shouldCreateEventWithoutImage() {
        // ARRANGE
        CreateEventCommand command = new CreateEventCommand(
                "Test Event",
                "Description",
                "Location",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                null,
                null,
                null
        );
        String initialSlug = "test-event";

        when(slugGeneratorUtil.generateSlug(anyString())).thenReturn(initialSlug);
        when(eventRepositoryPort.existsBySlug(initialSlug)).thenReturn(false);
        when(eventRepositoryPort.save(any(Event.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        Event result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertNull(result.getBannerUrl());
        verify(slugGeneratorUtil).generateSlug(command.title());
        verifyNoInteractions(fileStoragePort);
        verify(fileStorageUtil, never()).isAllowedImage(anyString(), anyString());
        verify(fileStorageUtil, never()).generateUniqueFileKey(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should throw InvalidImageException when file type is not allowed")
    void shouldThrowExceptionForInvalidImage() {
        // ARRANGE
        CreateEventCommand command = createValidCommand();
        when(fileStorageUtil.isAllowedImage(anyString(), anyString())).thenReturn(false);

        // ACT & ASSERT
        assertThrows(InvalidImageException.class, () -> useCase.execute(command));
        verifyNoInteractions(fileStoragePort);
        verifyNoInteractions(eventRepositoryPort);
    }

    @Test
    @DisplayName("Should delete uploaded file if database save fails")
    void shouldInitiateCompensationOnFileUploadFailure() {
        // ARRANGE
        CreateEventCommand command = createValidCommand();
        String fileKey = "events/to-be-deleted.jpg";

        when(fileStorageUtil.isAllowedImage(anyString(), anyString())).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey(anyString(), anyString(), anyString())).thenReturn(fileKey);
        when(slugGeneratorUtil.generateSlug(anyString())).thenReturn("slug");
        when(eventRepositoryPort.existsBySlug(anyString())).thenReturn(false);
        when(eventRepositoryPort.save(any(Event.class))).thenThrow(new RuntimeException("DB Error"));

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () -> useCase.execute(command));
        verify(fileStorageUtil).deleteSilently(fileStoragePort, fileKey);
    }

    private CreateEventCommand createValidCommand() {
        return new CreateEventCommand(
                "Test Event",
                "Description",
                "Location",
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                mock(InputStream.class),
                "image/jpeg",
                "test.jpg"
        );
    }
}
