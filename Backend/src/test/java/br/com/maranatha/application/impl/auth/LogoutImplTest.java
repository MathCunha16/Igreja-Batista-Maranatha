package br.com.maranatha.application.impl.auth;

import br.com.maranatha.application.port.out.persistence.RefreshTokenRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LogoutImplTest {

    @Mock
    private RefreshTokenRepositoryPort refreshTokenRepositoryPort;

    @InjectMocks
    private LogoutImpl useCase;

    @Test
    @DisplayName("Should logout successfully by deleting the refresh token")
    void shouldLogoutSuccessfully(){
        // ARRANGE
        String refreshToken = "refresh_token";

        // ACT
        useCase.logout(refreshToken);

        // ASSERT
        verify(refreshTokenRepositoryPort, times(1)).deleteByToken(refreshToken);
    }

}