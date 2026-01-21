package br.com.maranatha.application.impl.auth;

import br.com.maranatha.application.exception.InvalidTokenException;
import br.com.maranatha.application.exception.TokenExpiredException;
import br.com.maranatha.application.port.in.auth.LoginOutput;
import br.com.maranatha.application.port.out.persistence.RefreshTokenRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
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

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenImplTest {

    @Mock
    private RefreshTokenRepositoryPort refreshTokenRepositoryPort;
    @Mock
    private TokenManagementPort tokenManagementPort;
    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private RefreshTokenImpl useCase;

    @Test
    @DisplayName("Should rotate tokens successfully when refresh token is valid")
    void shouldRotateTokenSuccessfully() {
        // ARRANGE
        String oldTokenString = "old_refresh_uuid";
        UUID userId = UUID.randomUUID();
        UUID oldTokenId = UUID.randomUUID();

        User user = new User();
        user.setId(userId);
        user.setEmail("matheus@gmail.com");

        RefreshToken oldToken = new RefreshToken();
        oldToken.setId(oldTokenId);
        oldToken.setUserId(userId);
        oldToken.setToken(oldTokenString);
        oldToken.setExpiresAt(LocalDateTime.now().plusDays(1));

        when(refreshTokenRepositoryPort.findByToken(oldTokenString))
                .thenReturn(Optional.of(oldToken));
        when(userRepositoryPort.findById(userId))
                .thenReturn(Optional.of(user));

        // mocked generated tokens
        when(tokenManagementPort.generateAccessToken(user)).thenReturn("new_jwt_access");
        when(tokenManagementPort.generateRefreshToken(user)).thenReturn("new_refresh_uuid");
        when(tokenManagementPort.getAccessTokenExpirationTime()).thenReturn(3600L);

        // ACT
        LoginOutput output = useCase.refreshToken(oldTokenString);

        // ASSERT
        assertNotNull(output);
        assertEquals("new_jwt_access", output.accessToken());
        assertEquals("new_refresh_uuid", output.refreshToken());
        assertEquals(3600L, output.expiresIn());

        verify(refreshTokenRepositoryPort, times(1)).deleteById(oldTokenId);

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepositoryPort, times(1)).save(captor.capture());

        RefreshToken newTokenSaved = captor.getValue();
        assertNotNull(newTokenSaved.getId());
        assertEquals(userId, newTokenSaved.getUserId());
        assertEquals("new_refresh_uuid", newTokenSaved.getToken());
        assertTrue(newTokenSaved.getExpiresAt().isAfter(LocalDateTime.now()));
        assertNotEquals(oldTokenString, newTokenSaved.getToken());

    }

    @Test
    @DisplayName("Should throw InvalidTokenException when token not found")
    void shouldThrowExceptionWhenTokenNotFound() {
        // ARRANGE
        String invalidToken = "invalid_refresh_token";
        when(refreshTokenRepositoryPort.findByToken(invalidToken))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(InvalidTokenException.class, () -> useCase.refreshToken(invalidToken));

        verify(refreshTokenRepositoryPort, never()).deleteById(any());
        verify(refreshTokenRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("Should throw TokenExpiredException when token is expired")
    void shouldThrowExceptionWhenTokenExpired() {
        // ARRANGE
        String expiredTokenString = "expired_refresh_token";
        RefreshToken expiredToken = new RefreshToken();
        expiredToken.setExpiresAt(LocalDateTime.now().minusDays(1));

        when(refreshTokenRepositoryPort.findByToken(expiredTokenString)).thenReturn(Optional.of(expiredToken));

        // ACT & ASSERT
        assertThrows(TokenExpiredException.class, () -> useCase.refreshToken(expiredTokenString));

        verifyNoInteractions(tokenManagementPort);
        verify(refreshTokenRepositoryPort, never()).save(any());

    }
}