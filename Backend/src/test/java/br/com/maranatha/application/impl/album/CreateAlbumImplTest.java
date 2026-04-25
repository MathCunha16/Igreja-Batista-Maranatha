package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.CreateAlbumCommand;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Album;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.InputStream;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateAlbumImplTest {

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;
    @Mock
    private CultoRepositoryPort cultoRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;
    @Mock
    private FileStoragePort fileStoragePort;
    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private CreateAlbumImpl useCase;

    @Test
    @DisplayName("Should create album successfully")
    void shouldCreateAlbumSuccessfully() {
        InputStream inputStream = mock(InputStream.class);
        UUID cultoId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        CreateAlbumCommand command = new CreateAlbumCommand(
                "Album Title",
                "Album description",
                cultoId,
                eventId,
                "https://example.com/album",
                inputStream,
                "image/jpeg",
                "cover.jpg"
        );

        when(fileStorageUtil.isAllowedImage("cover.jpg", "image/jpeg")).thenReturn(true);
        when(cultoRepositoryPort.existsById(cultoId)).thenReturn(true);
        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("albums", "cover.jpg", "image/jpeg")).thenReturn("albums/cover.jpg");
        when(fileStorageUtil.buildPublicUrl("albums/cover.jpg")).thenReturn("http://storage/albums/cover.jpg");
        when(albumRepositoryPort.save(any(Album.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Album result = useCase.execute(command);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertNotNull(result.getCreatedAt());
        assertEquals("Album Title", result.getTitle());
        assertEquals("Album description", result.getDescription());
        assertEquals(cultoId, result.getCultoId());
        assertEquals(eventId, result.getEventId());
        assertEquals("https://example.com/album", result.getExternalLinkUrl());
        assertEquals("http://storage/albums/cover.jpg", result.getCoverPhotoUrl());
        verify(fileStoragePort).upload("albums/cover.jpg", inputStream, "image/jpeg");
        verify(albumRepositoryPort).save(any(Album.class));
    }

    @Test
    @DisplayName("Should throw InvalidImageException when image is invalid")
    void shouldThrowInvalidImageExceptionWhenImageIsInvalid() {
        CreateAlbumCommand command = new CreateAlbumCommand(
                "Album Title",
                "Album description",
                null,
                null,
                null,
                mock(InputStream.class),
                "application/pdf",
                "cover.pdf"
        );

        when(fileStorageUtil.isAllowedImage("cover.pdf", "application/pdf")).thenReturn(false);

        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        verifyNoInteractions(cultoRepositoryPort, eventRepositoryPort, fileStoragePort, albumRepositoryPort);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when culto does not exist")
    void shouldThrowResourceNotFoundExceptionWhenCultoDoesNotExist() {
        UUID cultoId = UUID.randomUUID();
        CreateAlbumCommand command = new CreateAlbumCommand(
                "Album Title",
                "Album description",
                cultoId,
                null,
                null,
                mock(InputStream.class),
                "image/jpeg",
                "cover.jpg"
        );

        when(fileStorageUtil.isAllowedImage("cover.jpg", "image/jpeg")).thenReturn(true);
        when(cultoRepositoryPort.existsById(cultoId)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(cultoRepositoryPort).existsById(cultoId);
        verifyNoInteractions(eventRepositoryPort, fileStoragePort, albumRepositoryPort);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event does not exist")
    void shouldThrowResourceNotFoundExceptionWhenEventDoesNotExist() {
        UUID eventId = UUID.randomUUID();
        CreateAlbumCommand command = new CreateAlbumCommand(
                "Album Title",
                "Album description",
                null,
                eventId,
                null,
                mock(InputStream.class),
                "image/jpeg",
                "cover.jpg"
        );

        when(fileStorageUtil.isAllowedImage("cover.jpg", "image/jpeg")).thenReturn(true);
        when(eventRepositoryPort.existsById(eventId)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(eventRepositoryPort).existsById(eventId);
        verifyNoInteractions(fileStoragePort, albumRepositoryPort);
    }

    @Test
    @DisplayName("Should delete uploaded file when saving album fails")
    void shouldDeleteUploadedFileWhenSavingAlbumFails() {
        InputStream inputStream = mock(InputStream.class);
        CreateAlbumCommand command = new CreateAlbumCommand(
                "Album Title",
                "Album description",
                null,
                null,
                null,
                inputStream,
                "image/jpeg",
                "cover.jpg"
        );

        when(fileStorageUtil.isAllowedImage("cover.jpg", "image/jpeg")).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("albums", "cover.jpg", "image/jpeg")).thenReturn("albums/cover.jpg");
        when(fileStorageUtil.buildPublicUrl("albums/cover.jpg")).thenReturn("http://storage/albums/cover.jpg");
        when(albumRepositoryPort.save(any(Album.class))).thenThrow(new RuntimeException("DB error"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> useCase.execute(command));

        assertEquals("DB error", exception.getMessage());
        verify(fileStoragePort).upload("albums/cover.jpg", inputStream, "image/jpeg");
        verify(fileStorageUtil).deleteSilently(fileStoragePort, "albums/cover.jpg");
    }
}