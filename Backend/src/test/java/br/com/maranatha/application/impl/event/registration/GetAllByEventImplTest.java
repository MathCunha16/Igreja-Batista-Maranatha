package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Registration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetAllByEventImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;
    @Mock
    private EventRepositoryPort eventRepositoryPort;

    @InjectMocks
    private GetAllByEventImpl useCase;

    @Test
    @DisplayName("Should get all registrations by event successfully")
    void shouldGetAllByEventSuccessfully() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        int page = 0;
        int size = 10;
        Page<Registration> pageResult = new PageImpl<>(List.of(new Registration()));

        when(eventRepositoryPort.existsById(eventId)).thenReturn(true);
        when(registrationRepositoryPort.findAllByEventId(eventId, page, size)).thenReturn(pageResult);

        // ACT
        Page<Registration> result = useCase.execute(eventId, page, size);

        // ASSERT
        assertNotNull(result);
        assertFalse(result.isEmpty());
        verify(registrationRepositoryPort).findAllByEventId(eventId, page, size);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when event not found")
    void shouldThrowExceptionWhenEventNotFound() {
        // ARRANGE
        UUID eventId = UUID.randomUUID();
        when(eventRepositoryPort.existsById(eventId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(eventId, 0, 10));
    }
}
