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

    @Test
    @DisplayName("Should trigger duplicate check when only title is updated")
    void shouldTriggerDuplicateCheckWhenOnlyTitleUpdated() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        Song song = new Song();
        song.setId(id);
        song.setTitle("Old Title");
        song.setArtist("Artist");

        // Only title provided – artist is null in the command
        UpdateSongCommand command = new UpdateSongCommand(id, "New Title", null);

        when(songRepositoryPort.findById(id)).thenReturn(Optional.of(song));
        when(songRepositoryPort.existsByTitleAndArtist("New Title", "Artist")).thenReturn(true);

        // ACT & ASSERT
        assertThrows(ResourceAlreadyExistsException.class, () -> useCase.execute(command));
        verify(songRepositoryPort).existsByTitleAndArtist("New Title", "Artist");
    }

    @Test
    @DisplayName("Should trigger duplicate check when only artist is updated")
    void shouldTriggerDuplicateCheckWhenOnlyArtistUpdated() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        Song song = new Song();
        song.setId(id);
        song.setTitle("Title");
        song.setArtist("Old Artist");

        // Only artist provided – title is null in the command
        UpdateSongCommand command = new UpdateSongCommand(id, null, "New Artist");

        when(songRepositoryPort.findById(id)).thenReturn(Optional.of(song));
        when(songRepositoryPort.existsByTitleAndArtist("Title", "New Artist")).thenReturn(true);

        // ACT & ASSERT
        assertThrows(ResourceAlreadyExistsException.class, () -> useCase.execute(command));
        verify(songRepositoryPort).existsByTitleAndArtist("Title", "New Artist");
    }

    @Test
    @DisplayName("Should not trigger duplicate check when title and artist are unchanged")
    void shouldNotTriggerDuplicateCheckWhenNothingChanges() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        Song song = new Song();
        song.setId(id);
        song.setTitle("Title");
        song.setArtist("Artist");

        // Command sends the same values → no change detected
        UpdateSongCommand command = new UpdateSongCommand(id, "Title", "Artist");

        when(songRepositoryPort.findById(id)).thenReturn(Optional.of(song));
        when(songRepositoryPort.save(any(Song.class))).thenAnswer(i -> i.getArgument(0));

        // ACT
        useCase.execute(command);

        // ASSERT – duplicate check should NOT have been called
        verify(songRepositoryPort, never()).existsByTitleAndArtist(any(), any());
        verify(songRepositoryPort).save(song);
    }

    @Test
    @DisplayName("Should not throw NPE when existing song has null artist and artist is being updated")
    void shouldHandleNullArtistOnExistingSongSafely() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        Song song = new Song();
        song.setId(id);
        song.setTitle("Title");
        song.setArtist(null); // nullable column

        UpdateSongCommand command = new UpdateSongCommand(id, null, "New Artist");

        when(songRepositoryPort.findById(id)).thenReturn(Optional.of(song));
        when(songRepositoryPort.existsByTitleAndArtist("Title", "New Artist")).thenReturn(false);
        when(songRepositoryPort.save(any(Song.class))).thenAnswer(i -> i.getArgument(0));

        // ACT – must not throw NullPointerException
        Song result = useCase.execute(command);

        // ASSERT
        assertEquals("New Artist", result.getArtist());
        verify(songRepositoryPort).existsByTitleAndArtist("Title", "New Artist");
    }
}
