package br.com.maranatha.application.impl.song;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteSongImplTest {

    @Mock
    private SongRepositoryPort songRepositoryPort;

    @InjectMocks
    private DeleteSongImpl useCase;

    @Test
    @DisplayName("Should delete song successfully")
    void shouldDeleteSongSuccessfully() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        when(songRepositoryPort.existsById(id)).thenReturn(true);

        // ACT
        useCase.execute(id);

        // ASSERT
        verify(songRepositoryPort).deleteById(id);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when song does not exist")
    void shouldThrowExceptionWhenSongNotFound() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        when(songRepositoryPort.existsById(id)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(id));
        verify(songRepositoryPort, never()).deleteById(any());
    }
}
