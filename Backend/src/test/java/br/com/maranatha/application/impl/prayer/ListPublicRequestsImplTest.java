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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListPublicRequestsImplTest {

    @Mock
    private PrayerRequestRepositoryPort repositoryPort;

    @InjectMocks
    private ListPublicRequestsImpl useCase;

    @Test
    @DisplayName("Should return a page of public prayer requests successfully")
    void shouldReturnPageOfPublicRequests() {
        // ARRANGE
        int page = 0;
        int size = 10;
        PrayerRequest publicRequest = new PrayerRequest();
        publicRequest.setPrivate(false);

        Page<PrayerRequest> expectedPage = new PageImpl<>(
                List.of(publicRequest),
                PageRequest.of(page, size),
                1
        );

        when(repositoryPort.findAllPublic(page, size)).thenReturn(expectedPage);

        // ACT
        Page<PrayerRequest> result = useCase.execute(page, size);

        // ASSERT
        assertNotNull(result);
        assertEquals(expectedPage, result);
        assertEquals(1, result.getTotalElements());

        verify(repositoryPort, times(1)).findAllPublic(page, size);
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should handle empty page when no public requests exist")
    void shouldHandleEmptyPage() {
        // ARRANGE
        int page = 0;
        int size = 20;
        Page<PrayerRequest> emptyPage = new PageImpl<>(
                Collections.emptyList(),
                PageRequest.of(page, size),
                0
        );

        when(repositoryPort.findAllPublic(page, size)).thenReturn(emptyPage);

        // ACT
        Page<PrayerRequest> result = useCase.execute(page, size);

        // ASSERT
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
        verify(repositoryPort, times(1)).findAllPublic(page, size);
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should propagate exception when repository fails")
    void shouldPropagateExceptionWhenRepositoryFails() {
        // ARRANGE
        int page = 1;
        int size = 5;
        String errorMessage = "Database unavailable";

        when(repositoryPort.findAllPublic(page, size))
                .thenThrow(new RuntimeException(errorMessage));

        // ACT & ASSERT
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> useCase.execute(page, size));

        assertEquals(errorMessage, ex.getMessage());
        verify(repositoryPort, times(1)).findAllPublic(page, size);
        verifyNoMoreInteractions(repositoryPort);
    }
}