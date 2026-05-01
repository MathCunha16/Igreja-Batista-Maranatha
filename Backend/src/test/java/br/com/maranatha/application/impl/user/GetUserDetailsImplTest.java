package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.ForbiddenAccessException;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetUserDetailsImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private GetUserDetailsImpl useCase;

    @Test
    @DisplayName("Should return user details when requester is the same user")
    void shouldReturnUserDetailsWhenRequesterIsTheSameUser() {
        UUID userId = UUID.randomUUID();
        User expectedUser = new User();
        expectedUser.setId(userId);
        expectedUser.setFullName("Matheus Prado");
        expectedUser.setEmail("matheusprado@gmail.com");

        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(expectedUser));

        User result = useCase.execute(userId, userId, false);

        assertNotNull(result);
        assertEquals(expectedUser, result);
        verify(userRepositoryPort, times(1)).findById(userId);
    }

    @Test
    @DisplayName("Should return user details when requester is admin")
    void shouldReturnUserDetailsWhenRequesterIsAdmin() {
        UUID requesterId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();
        User expectedUser = new User();
        expectedUser.setId(targetUserId);

        when(userRepositoryPort.findById(targetUserId)).thenReturn(Optional.of(expectedUser));

        User result = useCase.execute(requesterId, targetUserId, true);

        assertNotNull(result);
        assertEquals(expectedUser, result);
        verify(userRepositoryPort, times(1)).findById(targetUserId);
    }

    @Test
    @DisplayName("Should throw forbidden when requester is not admin and tries to access another user")
    void shouldThrowForbiddenWhenRequesterIsNotAdminAndTriesToAccessAnotherUser() {
        UUID requesterId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        ForbiddenAccessException exception = assertThrows(ForbiddenAccessException.class,
                () -> useCase.execute(requesterId, targetUserId, false));

        assertEquals("Not allowed to access this user", exception.getMessage());
        verify(userRepositoryPort, never()).findById(targetUserId);
    }

    @Test
    @DisplayName("Should throw exception when target user is not found")
    void shouldThrowExceptionWhenTargetUserIsNotFound() {
        UUID requesterId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        when(userRepositoryPort.findById(targetUserId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> useCase.execute(requesterId, targetUserId, true));

        assertEquals(String.format("%s not found with identifier: %s", "User", targetUserId), exception.getMessage());
        verify(userRepositoryPort, times(1)).findById(targetUserId);
    }
}