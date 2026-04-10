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
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemoveSongFromSetlistImplTest {

    @Mock
    private CultoRepositoryPort cultoRepositoryPort;

    @InjectMocks
    private RemoveSongFromSetlistImpl useCase;

    @Test
    @DisplayName("Should remove song from setlist successfully and shift positions")
    void shouldRemoveSongFromSetlistSuccessfully() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        UUID songId1 = UUID.randomUUID();
        UUID songId2 = UUID.randomUUID();

        Culto culto = new Culto(cultoId, "Title", LocalDateTime.now(), null, "Preacher", null, null, "thumb", new ArrayList<>());
        culto.addSong(songId1, 1);
        culto.addSong(songId2, 2);

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.of(culto));

        // ACT
        useCase.execute(cultoId, songId1);

        // ASSERT
        assertEquals(1, culto.getSetList().size());
        assertEquals(songId2, culto.getSetList().getFirst().getSongId());
        assertEquals(1, culto.getSetList().getFirst().getPosition(), "The remaining song should shift from position 2 to 1");
        verify(cultoRepositoryPort).save(culto);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when culto does not exist")
    void shouldThrowExceptionWhenCultoNotFound() {
        // ARRANGE
        UUID cultoId = UUID.randomUUID();
        UUID songId = UUID.randomUUID();

        when(cultoRepositoryPort.findById(cultoId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(cultoId, songId));
        verify(cultoRepositoryPort, never()).save(any());
    }
}
