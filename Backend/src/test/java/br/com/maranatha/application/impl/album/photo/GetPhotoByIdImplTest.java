package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.domain.model.Photo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetPhotoByIdImplTest {

    @Mock
    private PhotoRepositoryPort photoRepositoryPort;

    @InjectMocks
    private GetPhotoByIdImpl useCase;

    @Test
    @DisplayName("Should return photo when id exists")
    void shouldReturnPhotoWhenIdExists() {
        UUID photoId = UUID.randomUUID();
        Photo photo = new Photo();
        photo.setId(photoId);

        when(photoRepositoryPort.findById(photoId)).thenReturn(Optional.of(photo));

        Photo result = useCase.execute(photoId);

        assertNotNull(result);
        assertEquals(photoId, result.getId());
        verify(photoRepositoryPort).findById(photoId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when photo does not exist")
    void shouldThrowResourceNotFoundExceptionWhenPhotoDoesNotExist() {
        UUID photoId = UUID.randomUUID();

        when(photoRepositoryPort.findById(photoId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(photoId));

        verify(photoRepositoryPort).findById(photoId);
    }
}
