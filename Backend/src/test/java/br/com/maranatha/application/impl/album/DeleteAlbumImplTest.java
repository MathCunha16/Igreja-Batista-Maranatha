package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Album;
import br.com.maranatha.domain.model.Photo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteAlbumImplTest {

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;
    @Mock
    private PhotoRepositoryPort photoRepositoryPort;
    @Mock
    private FileStoragePort fileStoragePort;
    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private DeleteAlbumImpl useCase;

    @Test
    @DisplayName("Should delete album, cover file, and all photos successfully")
    void shouldDeleteAlbumAndCoverFileAndPhotosSuccessfully() {
        UUID albumId = UUID.randomUUID();
        Album album = new Album();
        album.setId(albumId);
        album.setCoverPhotoUrl("http://storage/albums/cover.jpg");

        Photo photo = new Photo();
        photo.setId(UUID.randomUUID());
        photo.setUrl("http://storage/albums/photo1.jpg");

        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.of(album));
        when(photoRepositoryPort.existsByAlbumId(albumId)).thenReturn(true);
        when(photoRepositoryPort.findAllByAlbumId(albumId)).thenReturn(List.of(photo));
        
        when(fileStorageUtil.extractFileKeyFromUrl("http://storage/albums/cover.jpg")).thenReturn("albums/cover.jpg");
        when(fileStorageUtil.extractFileKeyFromUrl("http://storage/albums/photo1.jpg")).thenReturn("albums/photo1.jpg");

        useCase.execute(albumId);

        verify(albumRepositoryPort).deleteById(albumId);
        verify(fileStoragePort).delete("albums/cover.jpg");
        verify(fileStoragePort).delete("albums/photo1.jpg");
    }

    @Test
    @DisplayName("Should delete album without deleting file when cover photo URL is blank and no photos exist")
    void shouldDeleteAlbumWithoutDeletingFileWhenCoverPhotoUrlIsBlank() {
        UUID albumId = UUID.randomUUID();
        Album album = new Album();
        album.setId(albumId);
        album.setCoverPhotoUrl("   ");

        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.of(album));
        when(photoRepositoryPort.existsByAlbumId(albumId)).thenReturn(false);

        useCase.execute(albumId);

        verify(albumRepositoryPort).deleteById(albumId);
        verify(photoRepositoryPort, never()).findAllByAlbumId(any());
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
        verifyNoInteractions(fileStoragePort, fileStorageUtil, photoRepositoryPort);
    }
}