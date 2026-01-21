package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.RefreshToken;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepositoryPort {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findById(UUID id);

    Optional<RefreshToken> findByToken(String token);

    void deleteById(UUID id);

    void deleteByToken(String token);

    // For future logout all devices feature
    // void deleteByUserId(UUID userId);
}
