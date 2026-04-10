package br.com.maranatha.application.impl.culto;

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
class GetAllCultosImplTest {

    @Mock
    private CultoRepositoryPort cultoRepositoryPort;

    @InjectMocks
    private GetAllCultosImpl useCase;

    @Test
    @DisplayName("Should return a page of cultos successfully")
    void shouldReturnPageOfCultos() {
        // ARRANGE
        int page = 0;
        int size = 10;

        Culto culto = new Culto();
        culto.setId(UUID.randomUUID());
        culto.setTitle("Culto de Domingo");
        culto.setDate(LocalDateTime.of(2026, 2, 15, 19, 0));

        List<Culto> cultoList = Collections.singletonList(culto);
        Page<Culto> expectedPage = new PageImpl<>(cultoList, PageRequest.of(page, size), cultoList.size());

        when(cultoRepositoryPort.findAll(page, size)).thenReturn(expectedPage);

        // ACT
        Page<Culto> result = useCase.execute(page, size);

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(culto.getId(), result.getContent().getFirst().getId());
        assertEquals(page, result.getNumber());
        assertEquals(size, result.getSize());

        verify(cultoRepositoryPort, times(1)).findAll(page, size);
    }

    @Test
    @DisplayName("Should return an empty page when no cultos exist")
    void shouldReturnEmptyPageWhenNoCultosFound() {
        // ARRANGE
        int page = 0;
        int size = 10;

        Page<Culto> emptyPage = Page.empty(PageRequest.of(page, size));

        when(cultoRepositoryPort.findAll(page, size)).thenReturn(emptyPage);

        // ACT
        Page<Culto> result = useCase.execute(page, size);

        // ASSERT
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(cultoRepositoryPort, times(1)).findAll(page, size);
    }
}
