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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdatePhotoCaptionImplTest {

    @Mock
    private PhotoRepositoryPort photoRepositoryPort;

    @InjectMocks
    private UpdatePhotoCaptionImpl useCase;

    @Test
    @DisplayName("Should update photo caption successfully")
    void shouldUpdatePhotoCaptionSuccessfully() {
        UUID photoId = UUID.randomUUID();
        String newCaption = "Updated caption";
        Photo photo = new Photo();
        photo.setId(photoId);
        photo.setCaption("Old caption");

        when(photoRepositoryPort.findById(photoId)).thenReturn(Optional.of(photo));
        when(photoRepositoryPort.save(any(Photo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Photo result = useCase.execute(photoId, newCaption);

        assertNotNull(result);
        assertEquals(newCaption, result.getCaption());
        verify(photoRepositoryPort).findById(photoId);
        verify(photoRepositoryPort).save(photo);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when photo does not exist")
    void shouldThrowResourceNotFoundExceptionWhenPhotoDoesNotExist() {
        UUID photoId = UUID.randomUUID();
        String newCaption = "Updated caption";

        when(photoRepositoryPort.findById(photoId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(photoId, newCaption));

        verify(photoRepositoryPort).findById(photoId);
    }
}
