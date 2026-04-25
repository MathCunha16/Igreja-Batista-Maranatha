package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.domain.model.Album;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetAllAlbumsImplTest {

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;

    @InjectMocks
    private GetAllAlbumsImpl useCase;

    @Test
    @DisplayName("Should return a page of albums")
    void shouldReturnPageOfAlbums() {
        int page = 0;
        int size = 10;
        Page<Album> albumPage = new PageImpl<>(List.of(new Album()));

        when(albumRepositoryPort.findAll(page, size)).thenReturn(albumPage);

        Page<Album> result = useCase.execute(page, size);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(albumRepositoryPort).findAll(page, size);
    }
}