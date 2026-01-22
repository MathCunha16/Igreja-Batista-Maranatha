package br.com.maranatha.adapter.out.persistence.refreshtoken;

import br.com.maranatha.adapter.out.persistence.user.SpringDataUserRepository;
import br.com.maranatha.adapter.out.persistence.user.UserEntity;
import br.com.maranatha.application.port.out.persistence.RefreshTokenRepositoryPort;
import br.com.maranatha.domain.model.RefreshToken;
import br.com.maranatha.infrastructure.exception.CryptoInfrastructureException;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Component
public class RefreshTokenPersistenceAdapter implements RefreshTokenRepositoryPort {

    private final SpringDataRefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenMapper mapper;
    private final SpringDataUserRepository userRepository;

    public RefreshTokenPersistenceAdapter(SpringDataRefreshTokenRepository refreshTokenRepository, RefreshTokenMapper mapper, SpringDataUserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.mapper = mapper;
        this.userRepository = userRepository;
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        UserEntity user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + refreshToken.getUserId()));

        String hashToken = hashToken(refreshToken.getToken());

        RefreshTokenEntity entity = mapper.toEntity(refreshToken, user, hashToken);
        refreshTokenRepository.save(entity);

        return refreshToken;
    }

    @Override
    public Optional<RefreshToken> findById(UUID id) {
        return refreshTokenRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        String hashToken = hashToken(token);
        return refreshTokenRepository.findByTokenHash(hashToken)
                .map(mapper::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        refreshTokenRepository.deleteById(id);
    }

    @Override
    public void deleteByToken(String token) {
        refreshTokenRepository.deleteByTokenHash(hashToken(token));
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new CryptoInfrastructureException("Fatal Error: SHA-256 algorithm not available in the environment", e);
        }
    }
}
