package br.com.maranatha.application.impl.song;

import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.song.UpdateSongCommand;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Song;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateSongImplTest {

    @Mock
    private SongRepositoryPort songRepositoryPort;

    @InjectMocks
    private UpdateSongImpl useCase;

    @Test
    @DisplayName("Should update song successfully")
    void shouldUpdateSongSuccessfully() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        Song song = new Song();
        song.setId(id);
        song.setTitle("Old Title");
        song.setArtist("Old Artist");

        UpdateSongCommand command = new UpdateSongCommand(id, "New Title", "New Artist");

        when(songRepositoryPort.findById(id)).thenReturn(Optional.of(song));
        when(songRepositoryPort.existsByTitleAndArtist("New Title", "New Artist")).thenReturn(false);
        when(songRepositoryPort.save(any(Song.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        Song result = useCase.execute(command);

        // ASSERT
        assertEquals("New Title", result.getTitle());
        assertEquals("New Artist", result.getArtist());
        assertNotNull(result.getUpdatedAt());
        verify(songRepositoryPort).save(song);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when song does not exist")
    void shouldThrowExceptionWhenSongNotFound() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        UpdateSongCommand command = new UpdateSongCommand(id, "Title", "Artist");
        when(songRepositoryPort.findById(id)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
    }

    @Test
    @DisplayName("Should throw ResourceAlreadyExistsException when new title and artist already exist for another song")
    void shouldThrowExceptionWhenDuplicateExists() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        Song song = new Song();
        song.setId(id);
        song.setTitle("Title");
        song.setArtist("Artist");

        UpdateSongCommand command = new UpdateSongCommand(id, "Other", "Artist");

        when(songRepositoryPort.findById(id)).thenReturn(Optional.of(song));
        when(songRepositoryPort.existsByTitleAndArtist("Other", "Artist")).thenReturn(true);

        // ACT & ASSERT
        assertThrows(ResourceAlreadyExistsException.class, () -> useCase.execute(command));
    }
}
