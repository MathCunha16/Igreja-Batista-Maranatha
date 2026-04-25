package br.com.maranatha.application.impl.song;

import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.port.in.song.CreateSongCommand;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Song;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateSongImplTest {

    @Mock
    private SongRepositoryPort songRepositoryPort;

    @InjectMocks
    private CreateSongImpl useCase;

    @Test
    @DisplayName("Should create song successfully")
    void shouldCreateSongSuccessfully() {
        // ARRANGE
        CreateSongCommand command = new CreateSongCommand("Title", "Artist");
        when(songRepositoryPort.existsByTitleAndArtist("Title", "Artist")).thenReturn(false);
        when(songRepositoryPort.save(any(Song.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        Song result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals("Title", result.getTitle());
        assertEquals("Artist", result.getArtist());
        assertNotNull(result.getId());
        assertNotNull(result.getCreatedAt());
        verify(songRepositoryPort).save(any(Song.class));
    }

    @Test
    @DisplayName("Should throw ResourceAlreadyExistsException when song already exists")
    void shouldThrowExceptionWhenSongExists() {
        // ARRANGE
        CreateSongCommand command = new CreateSongCommand("Existing", "Artist");
        when(songRepositoryPort.existsByTitleAndArtist("Existing", "Artist")).thenReturn(true);

        // ACT & ASSERT
        assertThrows(ResourceAlreadyExistsException.class, () -> useCase.execute(command));
        verify(songRepositoryPort, never()).save(any());
    }
}
