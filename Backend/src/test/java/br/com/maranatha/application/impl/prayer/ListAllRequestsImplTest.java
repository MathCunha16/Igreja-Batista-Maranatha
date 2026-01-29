package br.com.maranatha.application.impl.prayer;

import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListAllRequestsImplTest {

    @Mock
    private PrayerRequestRepositoryPort repositoryPort;

    @InjectMocks
    private ListAllRequestsImpl useCase;

    @Test
    @DisplayName("Should return the page of all prayer requests from repository")
    void shouldReturnPageFromRepository() {
        // ARRANGE
        int page = 0;
        int size = 10;
        Page<PrayerRequest> expectedPage = new PageImpl<>(Collections.singletonList(new PrayerRequest()), PageRequest.of(page, size), 1);

        when(repositoryPort.findAll(page, size)).thenReturn(expectedPage);

        // ACT
        Page<PrayerRequest> result = useCase.execute(page, size);

        // ASSERT
        assertEquals(expectedPage, result);
        assertEquals(1, result.getTotalElements());
        verify(repositoryPort, times(1)).findAll(page, size);
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should call repository findAll with correct pagination parameters")
    void shouldCallFindAllWithCorrectParameters() {
        // ARRANGE
        int page = 2;
        int size = 20;
        Page<PrayerRequest> mockPage =  new PageImpl<>(Collections.emptyList(), PageRequest.of(page, size), 0);

        when(repositoryPort.findAll(page, size)).thenReturn(mockPage);

        // ACT
        Page<PrayerRequest> result = useCase.execute(page, size);

        // ASSERT
        assertEquals(mockPage, result);
        verify(repositoryPort, times(1)).findAll(page, size);
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should handle empty page correctly")
    void shouldHandleEmptyPage() {
        // ARRANGE
        int page = 0;
        int size = 10;
        Page<PrayerRequest> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(page, size), 0);

        when(repositoryPort.findAll(page, size)).thenReturn(emptyPage);

        // ACT
        Page<PrayerRequest> result = useCase.execute(page, size);

        // ASSERT
        assertEquals(emptyPage, result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
        verify(repositoryPort, times(1)).findAll(page, size);
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should propagate exception when repository findAll fails")
    void shouldPropagateExceptionWhenRepositoryFails() {
        // ARRANGE
        int page = 0;
        int size = 10;

        when(repositoryPort.findAll(page, size))
                .thenThrow(new RuntimeException("Database connection error"));

        // ACT + ASSERT
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> useCase.execute(page, size));

        assertEquals("Database connection error", ex.getMessage());
        verify(repositoryPort, times(1)).findAll(page, size);
        verifyNoMoreInteractions(repositoryPort);
    }

}