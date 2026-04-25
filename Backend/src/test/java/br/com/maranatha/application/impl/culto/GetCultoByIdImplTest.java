package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceNotFoundException;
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

    @InjectMocks
    private GetCultoByIdImpl useCase;

    @Test
    @DisplayName("Should return culto when it exists")
    void shouldReturnCultoWhenFound() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        Culto expectedCulto = new Culto();
        expectedCulto.setId(id);
        expectedCulto.setTitle("Culto de Domingo");
        expectedCulto.setDate(LocalDateTime.of(2026, 2, 15, 19, 0));
        expectedCulto.setPreacherName("Pr. Joao");
        expectedCulto.setThumbnailUrl("https://img.youtube.com/vi/abc123/hqdefault.jpg");

        when(cultoRepositoryPort.findById(id)).thenReturn(Optional.of(expectedCulto));

        // ACT
        Culto result = useCase.execute(id);

        // ASSERT
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("Culto de Domingo", result.getTitle());
        assertEquals("Pr. Joao", result.getPreacherName());

        verify(cultoRepositoryPort, times(1)).findById(id);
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
    }
}
