package br.com.maranatha.adapter.in.scheduler;

import br.com.maranatha.adapter.out.persistence.refreshtoken.RefreshTokenEntity;
import br.com.maranatha.adapter.out.persistence.refreshtoken.SpringDataRefreshTokenRepository;
import br.com.maranatha.adapter.out.persistence.user.SpringDataUserRepository;
import br.com.maranatha.adapter.out.persistence.user.UserEntity;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TokenCleanupSchedulerIT  extends BaseIntegrationTest {

    @Autowired
    private TokenCleanupScheduler tokenCleanupScheduler;

    @Autowired
    private SpringDataRefreshTokenRepository refreshTokenRepository;

    @Autowired
    private SpringDataUserRepository userRepository;

    @Test
    @DisplayName("Should delete ONLY expired tokens and keep valid ones")
    void shouldCleanupExpiredTokens() {
        // ARRANGE
        UserEntity user = createAndSaveUser();

        RefreshTokenEntity expiredToken = new RefreshTokenEntity();
        expiredToken.setId(UUID.randomUUID());
        expiredToken.setUser(user);
        expiredToken.setTokenHash("expired_token");
        expiredToken.setExpiresAt(LocalDateTime.now().minusDays(1));
        refreshTokenRepository.save(expiredToken);

        RefreshTokenEntity validToken = new RefreshTokenEntity();
        validToken.setId(UUID.randomUUID());
        validToken.setUser(user);
        validToken.setTokenHash("valid_hash");
        validToken.setExpiresAt(LocalDateTime.now().plusDays(1));
        validToken.setCreatedAt(LocalDateTime.now());
        refreshTokenRepository.save(validToken);

        // ACT
        tokenCleanupScheduler.cleanupExpiredTokens();

        // ASSERT
        boolean expiredExists = refreshTokenRepository.existsById(expiredToken.getId());
        assertFalse(expiredExists, "Expired token should have been deleted");

        boolean validExists = refreshTokenRepository.existsById(validToken.getId());
        assertTrue(validExists, "Valid token should NOT have been deleted");

    }

    // Helper method
    private UserEntity createAndSaveUser() {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setFullName("Scheduler User");
        user.setEmail("scheduler@test.com");
        user.setHashedPassword("password");
        user.setRole(UserRole.MEMBER);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

}