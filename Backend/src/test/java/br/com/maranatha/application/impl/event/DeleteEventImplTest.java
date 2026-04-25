package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Event;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteEventImplTest {

    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @Mock
    private FileStoragePort fileStoragePort;

    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private DeleteEventImpl deleteEventUseCase;

    private UUID eventId;
    private Event event;

    @BeforeEach
    void setUp() {
        eventId = UUID.randomUUID();
        event = new Event();
        event.setId(eventId);
        event.setBannerUrl("http://localhost:9000/maranatha/events/image.jpg");
    }

    @Test
    void shouldDeleteEventAndImageSuccessfully() {
        // Arrange
        String fileKey = "events/image.jpg";
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));
        when(fileStorageUtil.extractFileKeyFromUrl(event.getBannerUrl())).thenReturn(fileKey);

        // Act
        deleteEventUseCase.execute(eventId);

        // Assert
        verify(fileStorageUtil).extractFileKeyFromUrl(event.getBannerUrl());
        verify(fileStorageUtil).deleteSilently(fileStoragePort, fileKey);
        verify(eventRepositoryPort).deleteById(eventId);
    }

    @Test
    void shouldDeleteEventSuccessfullyEvenIfBannerUrlIsNull() {
        // Arrange
        event.setBannerUrl(null);
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.of(event));

        // Act
        deleteEventUseCase.execute(eventId);

        // Assert
        verify(fileStorageUtil, never()).extractFileKeyFromUrl(anyString());
        verify(fileStorageUtil, never()).deleteSilently(any(), anyString());
        verify(eventRepositoryPort).deleteById(eventId);
    }

    @Test
    void shouldThrowExceptionWhenEventNotFound() {
        // Arrange
        when(eventRepositoryPort.findById(eventId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> deleteEventUseCase.execute(eventId));
        verify(eventRepositoryPort, never()).deleteById(any());
        verify(fileStoragePort, never()).delete(anyString());
    }
}
