package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.exception.ResourceNotFoundException;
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

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeletePhotoImplTest {

    @Mock
    private PhotoRepositoryPort photoRepositoryPort;
    @Mock
    private FileStoragePort fileStoragePort;
    @Mock
    private FileStorageUtil fileStorageUtil;

    @InjectMocks
    private DeletePhotoImpl useCase;

    @Test
    @DisplayName("Should delete photo successfully")
    void shouldDeletePhotoSuccessfully() {
        UUID photoId = UUID.randomUUID();
        Photo photo = new Photo();
        photo.setId(photoId);
        photo.setUrl("http://storage/albums/1/photos/photo.jpg");

        when(photoRepositoryPort.findById(photoId)).thenReturn(Optional.of(photo));
        when(fileStorageUtil.extractFileKeyFromUrl(photo.getUrl())).thenReturn("albums/1/photos/photo.jpg");

        useCase.execute(photoId);

        verify(photoRepositoryPort).findById(photoId);
        verify(photoRepositoryPort).deleteById(photoId);
        verify(fileStoragePort).delete("albums/1/photos/photo.jpg");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when photo does not exist")
    void shouldThrowResourceNotFoundExceptionWhenPhotoDoesNotExist() {
        UUID photoId = UUID.randomUUID();

        when(photoRepositoryPort.findById(photoId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(photoId));

        verify(photoRepositoryPort).findById(photoId);
        verifyNoMoreInteractions(photoRepositoryPort);
        verifyNoInteractions(fileStoragePort, fileStorageUtil);
    }
}
