package br.com.maranatha.application.impl.auth;

import br.com.maranatha.application.port.in.auth.LogoutUseCase;
import br.com.maranatha.application.port.out.persistence.RefreshTokenRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

public class LogoutImpl implements LogoutUseCase {

    private final RefreshTokenRepositoryPort refreshTokenRepositoryPort;

    public LogoutImpl(RefreshTokenRepositoryPort refreshTokenRepositoryPort) {
        this.refreshTokenRepositoryPort = refreshTokenRepositoryPort;
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepositoryPort.deleteByToken(refreshToken);
    }
}
