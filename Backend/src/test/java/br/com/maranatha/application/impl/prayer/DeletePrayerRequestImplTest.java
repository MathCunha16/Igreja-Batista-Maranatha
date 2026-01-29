package br.com.maranatha.application.impl.prayer;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeletePrayerRequestImplTest {

    @Mock
    private PrayerRequestRepositoryPort repositoryPort;

    @InjectMocks
    private DeletePrayerRequestImpl useCase;

    @Test
    @DisplayName("Should delete prayer request when user is the owner")
    void shouldDeleteWhenUserIsOwner() {
        // ARRANGE
        UUID prayerId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        PrayerRequest prayer = new PrayerRequest();
        prayer.setUserId(ownerId);

        when(repositoryPort.findById(prayerId)).thenReturn(Optional.of(prayer));

        // ACT
        useCase.execute(prayerId, ownerId, false);

        // ASSERT
        verify(repositoryPort, times(1)).deleteById(prayerId);
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should delete prayer request when user is admin (even if not owner)")
    void shouldDeleteWhenAdminEvenIfNotOwner() {
        // ARRANGE
        UUID prayerId = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();
        UUID otherOwnerId = UUID.randomUUID();
        PrayerRequest prayer = new PrayerRequest();
        prayer.setUserId(otherOwnerId); // different owner

        when(repositoryPort.findById(prayerId)).thenReturn(Optional.of(prayer));

        // ACT
        useCase.execute(prayerId, adminId, true);

        // ASSERT
        verify(repositoryPort, times(1)).deleteById(prayerId);
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should delete guest prayer request (userId null) when admin")
    void shouldDeleteGuestPrayerWhenAdmin() {
        // ARRANGE
        UUID prayerId = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();
        PrayerRequest prayer = new PrayerRequest();
        prayer.setUserId(null); // guest prayer

        when(repositoryPort.findById(prayerId)).thenReturn(Optional.of(prayer));

        // ACT
        useCase.execute(prayerId, adminId, true);

        // ASSERT
        verify(repositoryPort, times(1)).deleteById(prayerId);
        verifyNoMoreInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should delete own prayer request even if admin flag is true")
    void shouldDeleteOwnPrayerWhenAdminFlagIsTrue() {
        // ARRANGE
        UUID prayerId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        PrayerRequest prayer = new PrayerRequest();
        prayer.setUserId(ownerId);

        when(repositoryPort.findById(prayerId)).thenReturn(Optional.of(prayer));

        // ACT
        useCase.execute(prayerId, ownerId, true);

        // ASSERT
        verify(repositoryPort, times(1)).deleteById(prayerId);
    }

    @Test
    @DisplayName("Should throw Forbidden when user is neither owner nor admin")
    void shouldThrowForbiddenWhenNeitherOwnerNorAdmin() {
        // ARRANGE
        UUID prayerId = UUID.randomUUID();
        UUID attackerId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        PrayerRequest prayer = new PrayerRequest();
        prayer.setUserId(ownerId);

        when(repositoryPort.findById(prayerId)).thenReturn(Optional.of(prayer));

        // ACT + ASSERT
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> useCase.execute(prayerId, attackerId, false));

        assertEquals(HttpStatus.FORBIDDEN.value(), ex.getStatusCode().value());
        assertEquals("You are not allowed to delete this prayer request", ex.getReason());
        verify(repositoryPort, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should throw Forbidden when trying to delete guest prayer as non-admin")
    void shouldThrowForbiddenWhenDeletingGuestPrayerAsNonAdmin() {
        // ARRANGE
        UUID prayerId = UUID.randomUUID();
        UUID nonAdminId = UUID.randomUUID();
        PrayerRequest prayer = new PrayerRequest();
        prayer.setUserId(null); // guest prayer

        when(repositoryPort.findById(prayerId)).thenReturn(Optional.of(prayer));

        // ACT + ASSERT
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> useCase.execute(prayerId, nonAdminId, false));

        assertEquals(HttpStatus.FORBIDDEN.value(), ex.getStatusCode().value());
        assertEquals("You are not allowed to delete this prayer request", ex.getReason());
        verify(repositoryPort, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when prayer request does not exist")
    void shouldThrowNotFoundWhenPrayerDoesNotExist() {
        // ARRANGE
        UUID prayerId = UUID.randomUUID();
        UUID anyUserId = UUID.randomUUID();

        when(repositoryPort.findById(prayerId)).thenReturn(Optional.empty());

        // ACT + ASSERT
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> useCase.execute(prayerId, anyUserId, true));

        assertTrue(ex.getMessage().contains("Prayer Request"));
        verify(repositoryPort, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should propagate exception when repository deleteById fails")
    void shouldPropagateExceptionWhenDeleteFails() {
        // ARRANGE
        UUID prayerId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        PrayerRequest prayer = new PrayerRequest();
        prayer.setUserId(ownerId);

        when(repositoryPort.findById(prayerId)).thenReturn(Optional.of(prayer));
        doThrow(new RuntimeException("Database delete error"))
                .when(repositoryPort).deleteById(prayerId);

        // ACT + ASSERT
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> useCase.execute(prayerId, ownerId, false));

        assertEquals("Database delete error", ex.getMessage());
        verify(repositoryPort, times(1)).deleteById(prayerId);
    }

}