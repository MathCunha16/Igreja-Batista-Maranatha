package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.AddSongToSetlistCommand;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Culto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddSongToSetlistImplTest {

    @Mock
    private CultoRepositoryPort cultoRepositoryPort;

    @Mock
    private SongRepositoryPort songRepositoryPort;

    @InjectMocks
    private AddSongToSetlistImpl useCase;

    @Test
    @DisplayName("Should add song to setlist successfully")
    void shouldAddSongToSetlistSuccessfully() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        UUID songId = UUID.randomUUID();
        AddSongToSetlistCommand command = new AddSongToSetlistCommand(cultoId, songId, 1);

        Culto culto = new Culto(cultoId, "Title", LocalDateTime.now(), null, "Preacher", null, null, "thumb", new ArrayList<>());

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));
        when(songRepositoryPort.existsById(songId)).thenReturn(true);

        // ACT
        useCase.execute(command);

        // ASSERT
        assertEquals(1, culto.getSetList().size());
        assertEquals(songId, culto.getSetList().getFirst().getSongId());
        verify(cultoRepositoryPort).save(culto);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when culto does not exist")
    void shouldThrowExceptionWhenCultoNotFound() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        AddSongToSetlistCommand command = new AddSongToSetlistCommand(cultoId, UUID.randomUUID(), 1);

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
        verify(cultoRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when song does not exist")
    void shouldThrowExceptionWhenSongNotFound() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        UUID songId = UUID.randomUUID();
        AddSongToSetlistCommand command = new AddSongToSetlistCommand(cultoId, songId, 1);

        Culto culto = new Culto();

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));
        when(songRepositoryPort.existsById(songId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
        verify(cultoRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceAlreadyExistsException when song is already in setlist")
    void shouldThrowExceptionWhenSongAlreadyInSetlist() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        UUID songId = UUID.randomUUID();
        AddSongToSetlistCommand command = new AddSongToSetlistCommand(cultoId, songId, 2);

        Culto culto = new Culto(cultoId, "Title", LocalDateTime.now(), null, "Preacher", null, null, "thumb", new ArrayList<>());
        culto.addSong(songId, 1);

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));
        when(songRepositoryPort.existsById(songId)).thenReturn(true);

        // ACT & ASSERT
        assertThrows(ResourceAlreadyExistsException.class, () -> useCase.execute(command));
        verify(cultoRepositoryPort, never()).save(any());
    }
}
