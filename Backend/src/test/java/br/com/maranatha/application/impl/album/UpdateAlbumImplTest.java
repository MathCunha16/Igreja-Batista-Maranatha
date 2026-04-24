package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.CreateAlbumCommand;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Album;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateAlbumImplTest {

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;
    @Mock
    private FileStoragePort fileStoragePort;
    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private UpdateAlbumImpl useCase;

    private UUID albumId;
    private Album album;

    @BeforeEach
    void setUp() {
        albumId = UUID.randomUUID();
        album = new Album();
        album.setId(albumId);
        album.setTitle("Old Title");
        album.setDescription("Old description");
        album.setCoverPhotoUrl("http://storage/albums/old.jpg");
        album.setExternalLinkUrl("https://example.com/old");
    }

    @Test
    @DisplayName("Should update album basic info successfully")
    void shouldUpdateAlbumBasicInfoSuccessfully() {
        UUID cultoId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        CreateAlbumCommand command = new CreateAlbumCommand(
                "New Title",
                "New description",
                cultoId,
                eventId,
                "https://example.com/new",
                null,
                null,
                null
        );

        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.of(album));
        when(albumRepositoryPort.save(any(Album.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Album result = useCase.execute(albumId, command);

        assertEquals("New Title", result.getTitle());
        assertEquals("New description", result.getDescription());
        assertEquals(cultoId, result.getCultoId());
        assertEquals(eventId, result.getEventId());
        assertEquals("https://example.com/new", result.getExternalLinkUrl());
        assertNotNull(result.getUpdatedAt());
        verify(fileStoragePort, never()).upload(any(), any(), any());
    }

    @Test
    @DisplayName("Should update album image and delete old one successfully")
    void shouldUpdateAlbumImageAndDeleteOldOneSuccessfully() {
        InputStream inputStream = mock(InputStream.class);
        CreateAlbumCommand command = new CreateAlbumCommand(
                null,
                null,
                null,
                null,
                null,
                inputStream,
                "image/jpeg",
                "new-cover.jpg"
        );

        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.of(album));
        when(fileStorageUtil.extractFileKeyFromUrl("http://storage/albums/old.jpg")).thenReturn("albums/old.jpg");
        when(fileStorageUtil.isAllowedImage("new-cover.jpg", "image/jpeg")).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("albums", "new-cover.jpg", "image/jpeg")).thenReturn("albums/new.jpg");
        when(fileStorageUtil.buildPublicUrl("albums/new.jpg")).thenReturn("http://storage/albums/new.jpg");
        when(albumRepositoryPort.save(any(Album.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Album result = useCase.execute(albumId, command);

        assertEquals("http://storage/albums/new.jpg", result.getCoverPhotoUrl());
        verify(fileStoragePort).upload("albums/new.jpg", inputStream, "image/jpeg");
        verify(fileStorageUtil).deleteSilently(fileStoragePort, "albums/old.jpg");
    }

    @Test
    @DisplayName("Should throw InvalidImageException when new image is invalid")
    void shouldThrowInvalidImageExceptionWhenNewImageIsInvalid() {
        CreateAlbumCommand command = new CreateAlbumCommand(
                null,
                null,
                null,
                null,
                null,
                mock(InputStream.class),
                "application/pdf",
                "invalid.pdf"
        );

        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.of(album));
        when(fileStorageUtil.extractFileKeyFromUrl("http://storage/albums/old.jpg")).thenReturn("albums/old.jpg");
        when(fileStorageUtil.isAllowedImage("invalid.pdf", "application/pdf")).thenReturn(false);

        assertThrows(InvalidImageException.class, () -> useCase.execute(albumId, command));

        verify(fileStoragePort, never()).upload(any(), any(), any());
        verify(albumRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should delete new uploaded file when saving updated album fails")
    void shouldDeleteNewUploadedFileWhenSavingUpdatedAlbumFails() {
        InputStream inputStream = mock(InputStream.class);
        CreateAlbumCommand command = new CreateAlbumCommand(
                null,
                null,
                null,
                null,
                null,
                inputStream,
                "image/jpeg",
                "new-cover.jpg"
        );

        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.of(album));
        when(fileStorageUtil.extractFileKeyFromUrl("http://storage/albums/old.jpg")).thenReturn("albums/old.jpg");
        when(fileStorageUtil.isAllowedImage("new-cover.jpg", "image/jpeg")).thenReturn(true);
        when(fileStorageUtil.generateUniqueFileKey("albums", "new-cover.jpg", "image/jpeg")).thenReturn("albums/new.jpg");
        when(fileStorageUtil.buildPublicUrl("albums/new.jpg")).thenReturn("http://storage/albums/new.jpg");
        when(albumRepositoryPort.save(any(Album.class))).thenThrow(new RuntimeException("DB error"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> useCase.execute(albumId, command));

        assertEquals("DB error", exception.getMessage());
        verify(fileStoragePort).upload("albums/new.jpg", inputStream, "image/jpeg");
        verify(fileStorageUtil).deleteSilently(fileStoragePort, "albums/new.jpg");
        verify(fileStorageUtil, never()).deleteSilently(fileStoragePort, "albums/old.jpg");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when album does not exist")
    void shouldThrowResourceNotFoundExceptionWhenAlbumDoesNotExist() {
        CreateAlbumCommand command = new CreateAlbumCommand(
                "Title",
                "Description",
                null,
                null,
                null,
                null,
                null,
                null
        );

        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(albumId, command));

        verify(albumRepositoryPort, never()).save(any());
        verifyNoInteractions(fileStoragePort, fileStorageUtil);
    }
}