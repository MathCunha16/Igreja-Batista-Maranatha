package br.com.maranatha.adapter.out.persistence.refreshtoken;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataRefreshTokenRepository extends JpaRepository<RefreshTokenEntity, UUID> {

    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    void deleteByExpiresAtBefore(LocalDateTime now);

    // logout for all devices
    @Modifying
    void deleteByUserId(UUID userId);
}
