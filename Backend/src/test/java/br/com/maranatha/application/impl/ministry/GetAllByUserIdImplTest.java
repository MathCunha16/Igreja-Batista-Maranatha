package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetAllByUserIdImplTest {

    @Mock
    private MinistryRepositoryPort ministryRepositoryPort;

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private GetAllByUserIdImpl useCase;

    @Test
    @DisplayName("Should return a page of ministries when user exists")
    void shouldReturnPageWhenUserExists() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        int page = 0;
        int size = 10;

        Ministry ministry = new Ministry();
        ministry.setId(UUID.randomUUID());
        ministry.setName("Media Ministry");

        Page<Ministry> expectedPage = new PageImpl<>(List.of(ministry), PageRequest.of(page, size), 1);

        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(ministryRepositoryPort.findByMemberUserId(userId, page, size)).thenReturn(expectedPage);

        // ACT
        Page<Ministry> result = useCase.execute(userId, page, size);

        // ASSERT
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.getTotalElements());
        assertEquals("Media Ministry", result.getContent().getFirst().getName());

        verify(userRepositoryPort, times(1)).existsById(userId);
        verify(ministryRepositoryPort, times(1)).findByMemberUserId(userId, page, size);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user does not exist")
    void shouldThrowExceptionWhenUserNotFound() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        int page = 0;
        int size = 10;

        when(userRepositoryPort.existsById(userId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(userId, page, size));

        verify(userRepositoryPort, times(1)).existsById(userId);
        verify(ministryRepositoryPort, never()).findByMemberUserId(any(), anyInt(), anyInt());
    }

    @Test
    @DisplayName("Should return empty page when user exists but has no ministries")
    void shouldReturnEmptyPageWhenUserHasNoMinistries() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        int page = 0;
        int size = 10;

        Page<Ministry> emptyPage = Page.empty();

        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(ministryRepositoryPort.findByMemberUserId(userId, page, size)).thenReturn(emptyPage);

        // ACT
        Page<Ministry> result = useCase.execute(userId, page, size);

        // ASSERT
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userRepositoryPort, times(1)).existsById(userId);
        verify(ministryRepositoryPort, times(1)).findByMemberUserId(userId, page, size);
    }
}