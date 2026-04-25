package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.domain.model.Album;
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
class GetAlbumByIdImplTest {

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;

    @InjectMocks
    private GetAlbumByIdImpl useCase;

    @Test
    @DisplayName("Should return album when found by ID")
    void shouldReturnAlbumWhenFoundById() {
        UUID albumId = UUID.randomUUID();
        Album album = new Album();
        album.setId(albumId);
        album.setTitle("Album Title");

        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.of(album));

        Album result = useCase.execute(albumId);

        assertNotNull(result);
        assertEquals(albumId, result.getId());
        assertEquals("Album Title", result.getTitle());
        verify(albumRepositoryPort).findById(albumId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when album not found by ID")
    void shouldThrowResourceNotFoundExceptionWhenAlbumNotFoundById() {
        UUID albumId = UUID.randomUUID();
        when(albumRepositoryPort.findById(albumId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(albumId));

        verify(albumRepositoryPort).findById(albumId);
    }
}