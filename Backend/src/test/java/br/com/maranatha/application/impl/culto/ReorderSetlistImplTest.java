package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.ReorderSetlistCommand;
import br.com.maranatha.application.port.in.culto.SetListItemCommand;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReorderSetlistImplTest {

    @Mock
    private CultoRepositoryPort cultoRepositoryPort;

    @Mock
    private SongRepositoryPort songRepositoryPort;

    @InjectMocks
    private ReorderSetlistImpl useCase;

    @Test
    @DisplayName("Should reorder setlist successfully")
    void shouldReorderSetlistSuccessfully() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        UUID songId1 = UUID.randomUUID();
        UUID songId2 = UUID.randomUUID();

        Culto culto = new Culto(cultoId, "Title", LocalDateTime.now(), null, "Preacher", null, null, "thumb", new ArrayList<>());
        culto.addSong(songId1, 1);
        culto.addSong(songId2, 2);

        ReorderSetlistCommand command = new ReorderSetlistCommand(cultoId, List.of(
                new SetListItemCommand(songId1, 2),
                new SetListItemCommand(songId2, 1)
        ));

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));
        when(songRepositoryPort.existsById(any(UUID.class))).thenReturn(true);

        // ACT
        useCase.execute(command);

        // ASSERT
        assertEquals(2, culto.getSetList().size());
        assertEquals(2, culto.getSetList().stream().filter(i -> i.getSongId().equals(songId1)).findFirst().get().getPosition());
        assertEquals(1, culto.getSetList().stream().filter(i -> i.getSongId().equals(songId2)).findFirst().get().getPosition());
        verify(cultoRepositoryPort).save(culto);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when song in reorder list does not exist")
    void shouldThrowExceptionWhenSongNotFound() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        UUID songId = UUID.randomUUID();
        ReorderSetlistCommand command = new ReorderSetlistCommand(cultoId, List.of(new SetListItemCommand(songId, 1)));

        Culto culto = new Culto();

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));
        when(songRepositoryPort.existsById(songId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));
        verify(cultoRepositoryPort, never()).save(any());
    }
}
