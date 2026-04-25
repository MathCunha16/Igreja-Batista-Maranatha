package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Registration;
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
class GetRegistrationByIdImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;

    @InjectMocks
    private GetRegistrationByIdImpl useCase;

    @Test
    @DisplayName("Should get registration by id successfully")
    void shouldGetRegistrationByIdSuccessfully() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        Registration registration = new Registration();
        registration.setId(id);
        when(registrationRepositoryPort.findById(id)).thenReturn(Optional.of(registration));

        // ACT
        Registration result = useCase.execute(id);

        // ASSERT
        assertNotNull(result);
        assertEquals(id, result.getId());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when not found")
    void shouldThrowExceptionWhenNotFound() {
        // ARRANGE
        UUID id = UUID.randomUUID();
        when(registrationRepositoryPort.findById(id)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(id));
    }
}
