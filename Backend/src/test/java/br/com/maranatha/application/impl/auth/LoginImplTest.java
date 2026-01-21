package br.com.maranatha.application.impl.auth;

import br.com.maranatha.application.exception.InvalidCredentialsException;
import br.com.maranatha.application.port.in.auth.LoginCommand;
import br.com.maranatha.application.port.in.auth.LoginOutput;
import br.com.maranatha.application.port.out.persistence.RefreshTokenRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.application.port.out.security.TokenManagementPort;
import br.com.maranatha.domain.model.RefreshToken;
import br.com.maranatha.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PasswordEncoderPort passwordEncoderPort;

    @Mock
    private TokenManagementPort tokenManagementPort;

    @Mock
    private RefreshTokenRepositoryPort refreshTokenRepositoryPort;

    @InjectMocks
    private LoginImpl useCase;

    @Test
    @DisplayName("Should login successfully and save refresh token")
    void shouldLoginSuccessfully() {
        // ARRANGE
        LoginCommand command = new LoginCommand("matheus@gmail.com", "Password123");
        UUID userId = UUID.randomUUID();

        User user = new User();
        user.setId(userId);
        user.setEmail(command.email());
        user.setHashedPassword("hash_password");

        when(userRepositoryPort.findByEmail(command.email()))
                .thenReturn(Optional.of(user));
        when(passwordEncoderPort.matches(command.password(), user.getHashedPassword()))
                .thenReturn(true);

        when(tokenManagementPort.generateAccessToken(user))
                .thenReturn("jwt_access_token");
        when(tokenManagementPort.generateRefreshToken(user))
                .thenReturn("uuid_refresh_token");
        when(tokenManagementPort.getAccessTokenExpirationTime())
                .thenReturn(3600L);

        // ACT
        LoginOutput output = useCase.login(command);

        // ASSERT
        assertNotNull(output);
        assertEquals("jwt_access_token", output.accessToken());
        assertEquals("uuid_refresh_token", output.refreshToken());
        assertEquals(3600L, output.expiresIn());

        ArgumentCaptor<RefreshToken> refreshTokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);

        verify(refreshTokenRepositoryPort, times(1)).save(refreshTokenCaptor.capture());

        RefreshToken savedToken = refreshTokenCaptor.getValue();

        assertNotNull(savedToken.getId());
        assertEquals(userId, savedToken.getUserId());
        assertEquals("uuid_refresh_token", savedToken.getToken());
        assertNotNull(savedToken.getExpiresAt());
        assertNotNull(savedToken.getCreatedAt());

    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // ARRANGE
        LoginCommand command = new LoginCommand("notfinduser@gmail.com", "Password123");
        when(userRepositoryPort.findByEmail(command.email()))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(InvalidCredentialsException.class, () -> useCase.login(command));

        verify(passwordEncoderPort, never()).matches(any(), any());
        verifyNoInteractions(tokenManagementPort);
        verifyNoInteractions(refreshTokenRepositoryPort);

    }

    @Test
    @DisplayName("Should throw exception when password does not match")
    void shouldThrowExceptionWhenPasswordIsWrong() {
        // ARRANGE
        LoginCommand command = new LoginCommand("matheus@gmail.com", "wrong_password");

        User user = new User();
        user.setHashedPassword("correct_hash");

        when(userRepositoryPort.findByEmail(command.email()))
                .thenReturn(Optional.of(user));
        when(passwordEncoderPort.matches(command.password(), user.getHashedPassword()))
                .thenReturn(false);

        // ACT & ASSERT
        assertThrows(InvalidCredentialsException.class, () -> useCase.login(command));


        verifyNoInteractions(tokenManagementPort);
        verify(refreshTokenRepositoryPort, never()).save(any());
        verify(passwordEncoderPort, times(1))
                .matches(command.password(), user.getHashedPassword());

    }
}