package br.com.maranatha.adapter.in.scheduler;

import br.com.maranatha.adapter.out.persistence.refreshtoken.SpringDataRefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class TokenCleanupScheduler {

    private static final Logger logger = LoggerFactory.getLogger(TokenCleanupScheduler.class);
    private final SpringDataRefreshTokenRepository repository;

    public TokenCleanupScheduler(SpringDataRefreshTokenRepository repository) {
        this.repository = repository;
    }

    @Scheduled(cron = "0 0 0 * * *")  // Runs every day at midnight (00:00:00)
    @Transactional
    public void cleanupExpiredTokens(){
        logger.info("Starting expired tokens cleanup...");

        LocalDateTime now = LocalDateTime.now();
        repository.deleteByExpiresAtBefore(now);

        logger.info("Expired tokens cleanup finished. Removed tokens expired before {} ", now);
    }
}
