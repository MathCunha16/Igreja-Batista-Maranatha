package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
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
class GetAllByUserImplTest {

    @Mock
    private RegistrationRepositoryPort registrationRepositoryPort;
    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private GetAllByUserImpl useCase;

    @Test
    @DisplayName("Should get all registrations by user successfully")
    void shouldGetAllByUserSuccessfully() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        int page = 0;
        int size = 10;
        Page<Registration> pageResult = new PageImpl<>(List.of(new Registration()));

        when(userRepositoryPort.existsById(userId)).thenReturn(true);
        when(registrationRepositoryPort.findAllByUserId(userId, page, size)).thenReturn(pageResult);

        // ACT
        Page<Registration> result = useCase.execute(userId, page, size);

        // ASSERT
        assertNotNull(result);
        assertFalse(result.isEmpty());
        verify(registrationRepositoryPort).findAllByUserId(userId, page, size);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        when(userRepositoryPort.existsById(userId)).thenReturn(false);

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(userId, 0, 10));
    }
}
