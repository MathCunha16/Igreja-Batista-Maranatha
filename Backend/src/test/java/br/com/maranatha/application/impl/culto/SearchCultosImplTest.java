package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.port.in.culto.SearchCultosQuery;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.domain.model.Culto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchCultosImplTest {

    @Mock
    private CultoRepositoryPort cultoRepositoryPort;

    @InjectMocks
    private SearchCultosImpl useCase;

    @Test
    @DisplayName("Should return a paged list of worship services when search term is provided")
    void shouldReturnPagedCultosWhenSearchTermIsProvided() {
        // ARRANGE
        String searchTerm = "Domingo";
        int page = 0;
        int size = 10;
        SearchCultosQuery query = new SearchCultosQuery(searchTerm, page, size);

        Culto culto = new Culto();
        culto.setId(UUID.randomUUID());
        culto.setTitle("Culto de Domingo");
        culto.setPreacherName("Pastor João");
        culto.setDate(LocalDateTime.now());

        Page<Culto> expectedPage = new PageImpl<>(List.of(culto), PageRequest.of(page, size), 1);

        when(cultoRepositoryPort.search(searchTerm, page, size)).thenReturn(expectedPage);

        // ACT
        Page<Culto> result = useCase.execute(query);

        // ASSERT
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.getTotalElements());
        assertEquals(culto.getId(), result.getContent().getFirst().getId());
        assertEquals(culto.getTitle(), result.getContent().getFirst().getTitle());
        assertEquals(culto.getPreacherName(), result.getContent().getFirst().getPreacherName());

        verify(cultoRepositoryPort, times(1)).search(searchTerm, page, size);
    }

    @Test
    @DisplayName("Should return a paged list of all worship services when search term is null")
    void shouldReturnPagedCultosWhenSearchTermIsNull() {
        // ARRANGE
        String searchTerm = null;
        int page = 0;
        int size = 20;
        SearchCultosQuery query = new SearchCultosQuery(searchTerm, page, size);

        Culto culto1 = new Culto();
        culto1.setTitle("Culto 1");
        Culto culto2 = new Culto();
        culto2.setTitle("Culto 2");

        Page<Culto> expectedPage = new PageImpl<>(List.of(culto1, culto2), PageRequest.of(page, size), 2);

        when(cultoRepositoryPort.search(searchTerm, page, size)).thenReturn(expectedPage);

        // ACT
        Page<Culto> result = useCase.execute(query);

        // ASSERT
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        verify(cultoRepositoryPort, times(1)).search(searchTerm, page, size);
    }

    @Test
    @DisplayName("Should return an empty page when no worship services match the criteria")
    void shouldReturnEmptyPageWhenNoMatchFound() {
        // ARRANGE
        String searchTerm = "NonExistentCulto";
        int page = 0;
        int size = 10;
        SearchCultosQuery query = new SearchCultosQuery(searchTerm, page, size);

        Page<Culto> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(page, size), 0);

        when(cultoRepositoryPort.search(searchTerm, page, size)).thenReturn(emptyPage);

        // ACT
        Page<Culto> result = useCase.execute(query);

        // ASSERT
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(cultoRepositoryPort, times(1)).search(searchTerm, page, size);
    }
}
