package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Album;
import org.junit.jupiter.api.DisplayName;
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
class DeleteAlbumImplTest {

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;
    @Mock
    private FileStoragePort fileStoragePort;
    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private DeleteAlbumImpl useCase;

    @Test
    @DisplayName("Should delete album and cover file successfully")
    void shouldDeleteAlbumAndCoverFileSuccessfully() {
        UUID albumId = UUID.randomUUID();
        Album album = new Album();
        album.setId(albumId);
        album.setCoverPhotoUrl("http://storage/albums/cover.jpg");

        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.of(album));
        when(fileStorageUtil.extractFileKeyFromUrl("http://storage/albums/cover.jpg")).thenReturn("albums/cover.jpg");

        useCase.execute(albumId);

        verify(albumRepositoryPort).deleteById(albumId);
        verify(fileStoragePort).delete("albums/cover.jpg");
    }

    @Test
    @DisplayName("Should delete album without deleting file when cover photo URL is blank")
    void shouldDeleteAlbumWithoutDeletingFileWhenCoverPhotoUrlIsBlank() {
        UUID albumId = UUID.randomUUID();
        Album album = new Album();
        album.setId(albumId);
        album.setCoverPhotoUrl("   ");

        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.of(album));

        useCase.execute(albumId);

        verify(albumRepositoryPort).deleteById(albumId);
        verifyNoInteractions(fileStoragePort);
        verify(fileStorageUtil, never()).extractFileKeyFromUrl(anyString());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when album does not exist")
    void shouldThrowResourceNotFoundExceptionWhenAlbumDoesNotExist() {
        UUID albumId = UUID.randomUUID();
        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(albumId));

        verify(albumRepositoryPort, never()).deleteById(any());
        verifyNoInteractions(fileStoragePort, fileStorageUtil);
    }
}