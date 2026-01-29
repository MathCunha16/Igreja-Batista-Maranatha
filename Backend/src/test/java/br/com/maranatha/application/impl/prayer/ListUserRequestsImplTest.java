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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListUserRequestsImplTest {

    @Mock
    private PrayerRequestRepositoryPort repositoryPort;

    @InjectMocks
    private ListUserRequestsImpl useCase;

    @Test
    @DisplayName("Should return a page of prayer requests for a specific user")
    void shouldReturnPageOfUserRequests() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        int page = 0;
        int size = 10;

        PrayerRequest userRequest = new PrayerRequest();
        userRequest.setUserId(userId);

        Page<PrayerRequest> expectedPage = new PageImpl<>(
                List.of(userRequest),
                PageRequest.of(page, size),
                1
        );

        when(repositoryPort.findAllByUserId(userId, page, size)).thenReturn(expectedPage);

        // ACT
        Page<PrayerRequest> result = useCase.execute(userId, page, size);

        // ASSERT
        assertNotNull(result);
        assertEquals(expectedPage, result);
        assertEquals(1, result.getTotalElements());
        assertEquals(userId, result.getContent().getFirst().getUserId());

        verify(repositoryPort, times(1)).findAllByUserId(userId, page, size);
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should return empty page when user has no requests")
    void shouldReturnEmptyPageWhenUserHasNoRequests() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        int page = 0;
        int size = 20;

        Page<PrayerRequest> emptyPage = new PageImpl<>(
                Collections.emptyList(),
                PageRequest.of(page, size),
                0
        );

        when(repositoryPort.findAllByUserId(userId, page, size)).thenReturn(emptyPage);

        // ACT
        Page<PrayerRequest> result = useCase.execute(userId, page, size);

        // ASSERT
        assertTrue(result.isEmpty());
        verify(repositoryPort, times(1)).findAllByUserId(userId, page, size);
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should propagate exception when repository fails")
    void shouldPropagateExceptionWhenRepositoryFails() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        int page = 1;
        int size = 5;
        String errorMessage = "Database connection lost";

        when(repositoryPort.findAllByUserId(userId, page, size))
                .thenThrow(new RuntimeException(errorMessage));

        // ACT & ASSERT
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> useCase.execute(userId, page, size));

        assertEquals(errorMessage, ex.getMessage());
        verify(repositoryPort, times(1)).findAllByUserId(userId, page, size);
        verifyNoMoreInteractions(repositoryPort);
    }
}