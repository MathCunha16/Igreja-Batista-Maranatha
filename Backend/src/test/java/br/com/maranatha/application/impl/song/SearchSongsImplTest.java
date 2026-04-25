package br.com.maranatha.application.impl.song;

import br.com.maranatha.application.port.in.song.SearchSongsQuery;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Song;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchSongsImplTest {

    @Mock
    private SongRepositoryPort songRepositoryPort;

    @InjectMocks
    private SearchSongsImpl useCase;

    @Test
    @DisplayName("Should return a paged list of songs when search term is provided")
    void shouldReturnPagedSongsWhenSearchTermIsProvided() {
        // ARRANGE
        String searchTerm = "Glória";
        int page = 0;
        int size = 10;
        SearchSongsQuery query = new SearchSongsQuery(searchTerm, page, size);

        Song song = new Song();
        song.setId(UUID.randomUUID());
        song.setTitle("A Ele a Glória");
        song.setArtist("Diante do Trono");

        Page<Song> expectedPage = new PageImpl<>(List.of(song), PageRequest.of(page, size), 1);

        when(songRepositoryPort.search(searchTerm, page, size)).thenReturn(expectedPage);

        // ACT
        Page<Song> result = useCase.execute(query);

        // ASSERT
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.getTotalElements());
        assertEquals(song.getTitle(), result.getContent().getFirst().getTitle());
        verify(songRepositoryPort).search(searchTerm, page, size);
    }

    @Test
    @DisplayName("Should return an empty page when no songs match the criteria")
    void shouldReturnEmptyPageWhenNoMatchFound() {
        // ARRANGE
        String searchTerm = "NonExistent";
        SearchSongsQuery query = new SearchSongsQuery(searchTerm, 0, 10);

        Page<Song> emptyPage = new PageImpl<>(Collections.emptyList());

        when(songRepositoryPort.search(searchTerm, 0, 10)).thenReturn(emptyPage);

        // ACT
        Page<Song> result = useCase.execute(query);

        // ASSERT
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(songRepositoryPort).search(searchTerm, 0, 10);
    }
}
