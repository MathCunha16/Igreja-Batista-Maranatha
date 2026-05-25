package br.com.maranatha.application.impl.auth;

import br.com.maranatha.application.exception.InvalidTokenException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.auth.ResetPasswordCommand;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.application.port.out.security.RecoveryTokenPort;
import br.com.maranatha.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResetPasswordImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private RecoveryTokenPort recoveryTokenPort;

    @Mock
    private PasswordEncoderPort passwordEncoder;

    @InjectMocks
    private ResetPasswordImpl useCase;

    @Test
    @DisplayName("Should reset password successfully when token is valid and user exists")
    void shouldResetPasswordSuccessfully() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        String token = "valid-token";
        String rawPassword = "NewPassword123";
        String encodedPassword = "encodedPassword123";
        ResetPasswordCommand command = new ResetPasswordCommand(token, rawPassword);

        User user = new User();
        user.setId(userId);
        user.setHashedPassword("oldHashedPassword");

        when(recoveryTokenPort.extractUserId(token)).thenReturn(userId);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(recoveryTokenPort).validateRecoveryToken(token, user);
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(userRepositoryPort.save(user)).thenReturn(user);

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(recoveryTokenPort, times(1)).extractUserId(token);
        verify(userRepositoryPort, times(1)).findById(userId);
        verify(recoveryTokenPort, times(1)).validateRecoveryToken(token, user);
        verify(passwordEncoder, times(1)).encode(rawPassword);
        verify(userRepositoryPort, times(1)).save(user);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user in token does not exist")
    void shouldThrowExceptionWhenUserDoesNotExist() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        String token = "valid-token";
        ResetPasswordCommand command = new ResetPasswordCommand(token, "NewPassword123");

        when(recoveryTokenPort.extractUserId(token)).thenReturn(userId);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.execute(command));

        verify(recoveryTokenPort, times(1)).extractUserId(token);
        verify(userRepositoryPort, times(1)).findById(userId);
        verifyNoMoreInteractions(recoveryTokenPort);
        verifyNoInteractions(passwordEncoder);
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw InvalidTokenException when token verification fails")
    void shouldThrowExceptionWhenTokenVerificationFails() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        String token = "invalid-token";
        ResetPasswordCommand command = new ResetPasswordCommand(token, "NewPassword123");

        User user = new User();
        user.setId(userId);

        when(recoveryTokenPort.extractUserId(token)).thenReturn(userId);
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        doThrow(new InvalidTokenException()).when(recoveryTokenPort).validateRecoveryToken(token, user);

        // ACT & ASSERT
        assertThrows(InvalidTokenException.class, () -> useCase.execute(command));

        verify(recoveryTokenPort, times(1)).extractUserId(token);
        verify(userRepositoryPort, times(1)).findById(userId);
        verify(recoveryTokenPort, times(1)).validateRecoveryToken(token, user);
        verifyNoInteractions(passwordEncoder);
        verify(userRepositoryPort, never()).save(any(User.class));
    }
}
