package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.domain.model.Photo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetAllPhotosByAlbumImplTest {

    @Mock
    private PhotoRepositoryPort photoRepositoryPort;

    @InjectMocks
    private GetAllPhotosByAlbumImpl useCase;

    @Test
    @DisplayName("Should return all photos by album id")
    void shouldReturnAllPhotosByAlbumId() {
        UUID albumId = UUID.randomUUID();
        int page = 0;
        int size = 10;
        Photo photo = new Photo();
        Page<Photo> expectedPage = new PageImpl<>(List.of(photo));

        when(photoRepositoryPort.findAllByAlbumId(albumId, page, size)).thenReturn(expectedPage);

        Page<Photo> result = useCase.execute(albumId, page, size);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(photoRepositoryPort).findAllByAlbumId(albumId, page, size);
    }
}
