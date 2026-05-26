package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.GetCultoByIdOutput;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.domain.model.Culto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetCultoByIdImplTest {

    @Mock
    private CultoRepositoryPort cultoRepositoryPort;

    @Mock
    private AlbumRepositoryPort albumRepositoryPort;

    @InjectMocks
    private GetCultoByIdImpl useCase;

    @Test
    @DisplayName("Should return culto output with linked album flag when it exists")
    void shouldReturnCultoWhenFound() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        Culto expectedCulto = new Culto();
        expectedCulto.setId(id);
        expectedCulto.setTitle("Culto de Domingo");
        expectedCulto.setDate(LocalDateTime.of(2026, 2, 15, 19, 0));
        expectedCulto.setPreacherName("Pr. Joao");
        expectedCulto.setThumbnailUrl("https://img.youtube.com/vi/abc123/hqdefault.jpg");

        UUID albumId = UUID.randomUUID();
        br.com.maranatha.domain.model.Album expectedAlbum = new br.com.maranatha.domain.model.Album();
        expectedAlbum.setId(albumId);
        expectedAlbum.setCultoId(id);

        when(cultoRepositoryPort.findById(id)).thenReturn(Optional.of(expectedCulto));
        when(albumRepositoryPort.findByCultoId(id)).thenReturn(Optional.of(expectedAlbum));

        // ACT
        GetCultoByIdOutput result = useCase.execute(id);

        // ASSERT
        assertNotNull(result);
        assertEquals(id, result.culto().getId());
        assertEquals("Culto de Domingo", result.culto().getTitle());
        assertEquals("Pr. Joao", result.culto().getPreacherName());
        assertEquals(albumId, result.linkedAlbumId());

        verify(cultoRepositoryPort, times(1)).findById(id);
        verify(albumRepositoryPort, times(1)).findByCultoId(id);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when culto does not exist")
    void shouldThrowExceptionWhenNotFound() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        when(cultoRepositoryPort.findById(id)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(id));

        verify(cultoRepositoryPort, times(1)).findById(id);
        verify(albumRepositoryPort, never()).findByCultoId(any());
    }
}
