package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.User;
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
class GetUserSummaryImplTest {

    @Mock
    UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private GetUserSummaryImpl useCase;

    @Test
    @DisplayName("Should Return user successfully when user exists")
    void shouldReturnUserSuccessfullyWhenUserExists() {
        // ARRANGE
        UUID userID = UUID.randomUUID();

        User expectedUser = new User();
        expectedUser.setId(userID);
        expectedUser.setFullName("Matheus Prado");
        expectedUser.setEmail("matheusprado@gmail.com");
        expectedUser.setHashedPassword("hashedPassword");

        when(userRepositoryPort.findById(userID)).thenReturn(Optional.of(expectedUser));

        // ACT
        User result = useCase.execute(userID);

        // ASSERT
        assertNotNull(result);
        assertEquals(expectedUser, result);

        verify(userRepositoryPort, times(1)).findById(userID);
    }

    @Test
    @DisplayName("Should throw exception when user is not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // ARRANGE
        UUID userID = UUID.randomUUID();
        when(userRepositoryPort.findById(userID)).thenReturn(Optional.empty());

        // ACT & ASSERT
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> useCase.execute(userID));

        assertEquals(exception.getMessage(), String.format("%s not found with identifier: %s", "User", userID));
        verify(userRepositoryPort, times(1)).findById(userID);
    }
}