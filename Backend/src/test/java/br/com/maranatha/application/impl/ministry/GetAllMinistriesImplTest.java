package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetAllMinistriesImplTest {

    @Mock
    private MinistryRepositoryPort ministryRepositoryPort;

    @InjectMocks
    private GetAllMinistriesImpl useCase;

    @Test
    @DisplayName("Should return a page of ministries successfully")
    void shouldReturnPageOfMinistries() {
        // ARRANGE
        int page = 0;
        int size = 10;

        Ministry ministry = new Ministry();
        ministry.setName("Test Ministry");

        Page<Ministry> expectedPage = new PageImpl<>(List.of(ministry), PageRequest.of(page, size), 1);

        when(ministryRepositoryPort.findAll(page, size)).thenReturn(expectedPage);

        // ACT
        Page<Ministry> result = useCase.execute(page, size);

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Ministry", result.getContent().getFirst().getName());

        verify(ministryRepositoryPort, times(1)).findAll(page, size);
    }

    @Test
    @DisplayName("Should return empty page when no ministries found")
    void shouldReturnEmptyPage() {
        // ARRANGE
        int page = 0;
        int size = 10;
        Page<Ministry> emptyPage = Page.empty();

        when(ministryRepositoryPort.findAll(page, size)).thenReturn(emptyPage);

        // ACT
        Page<Ministry> result = useCase.execute(page, size);

        // ASSERT
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(ministryRepositoryPort, times(1)).findAll(page, size);
    }
}