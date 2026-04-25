package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.photo.CreatePhotoCommand;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Photo;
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
class CreatePhotoImplTest {

    @Mock
    private PhotoRepositoryPort photoRepositoryPort;
    @Mock
    private AlbumRepositoryPort albumRepositoryPort;
    @Mock
    private FileStoragePort fileStoragePort;
    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private CreatePhotoImpl useCase;

    @Test
    @DisplayName("Should create photo successfully")
    void shouldCreatePhotoSuccessfully() {
        UUID albumId = UUID.randomUUID();
        InputStream inputStream = mock(InputStream.class);
        CreatePhotoCommand command = new CreatePhotoCommand(
                albumId,
                "Cool photo",
                inputStream,
                "image/jpeg",
                "photo.jpg"
        );

        when(albumRepositoryPort.existsById(albumId)).thenReturn(true);
        when(fileStorageUtil.isAllowedImage("photo.jpg", "image/jpeg")).thenReturn(true);
        String expectedFileKey = "albums/" + albumId + "/photos/unique-photo.jpg";
        when(fileStorageUtil.generateUniqueFileKey("albums/" + albumId + "/photos", "photo.jpg", "image/jpeg"))
                .thenReturn(expectedFileKey);
        when(fileStorageUtil.buildPublicUrl(expectedFileKey)).thenReturn("http://storage/" + expectedFileKey);
        when(photoRepositoryPort.save(any(Photo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Photo result = useCase.execute(command);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(albumId, result.getAlbumId());
        assertEquals("Cool photo", result.getCaption());
        assertEquals("http://storage/" + expectedFileKey, result.getUrl());
        assertNotNull(result.getCreatedAt());

        verify(fileStoragePort).upload(expectedFileKey, inputStream, "image/jpeg");
        verify(photoRepositoryPort).save(any(Photo.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when album does not exist")
    void shouldThrowResourceNotFoundExceptionWhenAlbumDoesNotExist() {
        UUID albumId = UUID.randomUUID();
        CreatePhotoCommand command = new CreatePhotoCommand(
                albumId,
                "Caption",
                mock(InputStream.class),
                "image/jpeg",
                "photo.jpg"
        );

        when(albumRepositoryPort.existsById(albumId)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(albumRepositoryPort).existsById(albumId);
        verifyNoInteractions(fileStorageUtil, fileStoragePort, photoRepositoryPort);
    }

    @Test
    @DisplayName("Should throw InvalidImageException when file type is not allowed")
    void shouldThrowInvalidImageExceptionWhenFileTypeIsNotAllowed() {
        UUID albumId = UUID.randomUUID();
        CreatePhotoCommand command = new CreatePhotoCommand(
                albumId,
                "Caption",
                mock(InputStream.class),
                "application/pdf",
                "document.pdf"
        );

        when(albumRepositoryPort.existsById(albumId)).thenReturn(true);
        when(fileStorageUtil.isAllowedImage("document.pdf", "application/pdf")).thenReturn(false);

        assertThrows(InvalidImageException.class, () -> useCase.execute(command));

        verify(fileStorageUtil).isAllowedImage("document.pdf", "application/pdf");
        verifyNoInteractions(fileStoragePort, photoRepositoryPort);
    }

    @Test
    @DisplayName("Should delete uploaded file when saving to database fails")
    void shouldDeleteUploadedFileWhenSavingToDatabaseFails() {
        UUID albumId = UUID.randomUUID();
        InputStream inputStream = mock(InputStream.class);
        CreatePhotoCommand command = new CreatePhotoCommand(
                albumId,
                "Caption",
                inputStream,
                "image/jpeg",
                "photo.jpg"
        );

        when(albumRepositoryPort.existsById(albumId)).thenReturn(true);
        when(fileStorageUtil.isAllowedImage("photo.jpg", "image/jpeg")).thenReturn(true);
        String fileKey = "albums/" + albumId + "/photos/key.jpg";
        when(fileStorageUtil.generateUniqueFileKey(anyString(), anyString(), anyString())).thenReturn(fileKey);
        when(photoRepositoryPort.save(any(Photo.class))).thenThrow(new RuntimeException("DB error"));

        assertThrows(RuntimeException.class, () -> useCase.execute(command));

        verify(fileStoragePort).upload(fileKey, inputStream, "image/jpeg");
        verify(fileStorageUtil).deleteSilently(fileStoragePort, fileKey);
    }
}
