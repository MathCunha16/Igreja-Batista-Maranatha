package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.photo.ImportGooglePhotosCommand;
import br.com.maranatha.application.port.out.external.photo.ImportPhotosNotifierPort;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImportGooglePhotosImplTest {

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;

    @Mock
    private ImportPhotosNotifierPort importPhotosNotifierPort;

    @InjectMocks
    private ImportGooglePhotosImpl useCase;

    @Test
    @DisplayName("Should notify import successfully when album exists")
    void shouldNotifyImportSuccessfullyWhenAlbumExists() {
        UUID albumId = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();
        String googlePhotosUrl = "https://photos.app.goo.gl/test-album";
        ImportGooglePhotosCommand command = new ImportGooglePhotosCommand(albumId, googlePhotosUrl, adminId);

        when(albumRepositoryPort.existsById(albumId)).thenReturn(true);

        useCase.execute(command);

        verify(albumRepositoryPort).existsById(albumId);
        verify(importPhotosNotifierPort).notifyImport(albumId, googlePhotosUrl, adminId);
        verifyNoMoreInteractions(albumRepositoryPort, importPhotosNotifierPort);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when album does not exist")
    void shouldThrowResourceNotFoundExceptionWhenAlbumDoesNotExist() {
        UUID albumId = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();
        String googlePhotosUrl = "https://photos.app.goo.gl/test-album";
        ImportGooglePhotosCommand command = new ImportGooglePhotosCommand(albumId, googlePhotosUrl, adminId);

        when(albumRepositoryPort.existsById(albumId)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(albumRepositoryPort).existsById(albumId);
        verifyNoInteractions(importPhotosNotifierPort);
        verifyNoMoreInteractions(albumRepositoryPort);
    }
}
