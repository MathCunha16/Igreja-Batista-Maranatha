package br.com.maranatha.application.impl.prayer;

import br.com.maranatha.application.exception.ForbiddenAccessException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.prayer.UpdatePrayerStatusCommand;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
import br.com.maranatha.domain.model.enums.PrayerStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdatePrayerStatusImplTest {

    @Mock
    private PrayerRequestRepositoryPort repositoryPort;

    @InjectMocks
    private UpdatePrayerStatusImpl useCase;

    @Test
    @DisplayName("Should update prayer status successfully when user is Admin")
    void shouldUpdateStatusSuccessfully() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        PrayerStatus newStatus = PrayerStatus.PRAYED;

        UpdatePrayerStatusCommand command = new UpdatePrayerStatusCommand(id, newStatus, true);

        PrayerRequest existingRequest = new PrayerRequest();
        existingRequest.setId(id);
        existingRequest.setStatus(PrayerStatus.RECEIVED);

        when(repositoryPort.findById(id)).thenReturn(Optional.of(existingRequest));

        // ACT
        PrayerRequest result = useCase.execute(command);

        // ASSERT
        assertNotNull(result);
        assertEquals(newStatus, result.getStatus());
        assertEquals(id, result.getId());

        verify(repositoryPort, times(1)).save(existingRequest);
    }

    @Test
    @DisplayName("Should throw ForbiddenAccessException when user is NOT Admin")
    void shouldThrowForbiddenWhenNotAdmin() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        UpdatePrayerStatusCommand command = new UpdatePrayerStatusCommand(id, PrayerStatus.PRAYED, false);

        // ACT & ASSERT
        assertThrows(ForbiddenAccessException.class, () -> useCase.execute(command));

        verifyNoInteractions(repositoryPort);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when prayer request ID does not exist")
    void shouldThrowNotFoundWhenIdDoesNotExist() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        UpdatePrayerStatusCommand command = new UpdatePrayerStatusCommand(id, PrayerStatus.PRAYED, true);

        when(repositoryPort.findById(id)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(repositoryPort, times(1)).findById(id);
        verify(repositoryPort, never()).save(any());
    }
}