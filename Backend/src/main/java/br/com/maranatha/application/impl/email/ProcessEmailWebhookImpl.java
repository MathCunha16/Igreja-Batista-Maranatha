package br.com.maranatha.application.impl.email;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.email.ProcessEmailWebhookUseCase;
import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.enums.EmailStatus;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class ProcessEmailWebhookImpl implements ProcessEmailWebhookUseCase {

    private final EmailLogRepositoryPort emailLogRepositoryPort;

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(ProcessEmailWebhookImpl.class);

    public ProcessEmailWebhookImpl(EmailLogRepositoryPort emailLogRepositoryPort) {
        this.emailLogRepositoryPort = emailLogRepositoryPort;
    }

    @Override
    @Transactional
    public void processWebhook(UUID emailLogId, String event) {
        EmailLog emailLog = emailLogRepositoryPort.findById(emailLogId)
                .orElseThrow(() -> new ResourceNotFoundException("EmailLog", emailLogId));

        LocalDateTime now = LocalDateTime.now();

        switch (event) {
            case "delivered" -> {
                emailLog.changeStatusTo(EmailStatus.DELIVERED);
                emailLog.setUpdatedAt(now);
                emailLogRepositoryPort.save(emailLog);
            }

            case "unsubscribed" -> {
                emailLog.changeStatusTo(EmailStatus.UNSUBSCRIBED);
                emailLog.setUpdatedAt(now);
                emailLogRepositoryPort.save(emailLog);
            }

            case "invalid_email" -> {
                emailLog.changeStatusTo(EmailStatus.INVALID);
                emailLog.setUpdatedAt(now);
                emailLogRepositoryPort.save(emailLog);
            }

            case "blocked" -> {
                emailLog.changeStatusTo(EmailStatus.BLOCKED);
                emailLog.setUpdatedAt(now);
                emailLogRepositoryPort.save(emailLog);
            }

            case "deferred" -> {
                emailLog.changeStatusTo(EmailStatus.DEFERRED);
                emailLog.setUpdatedAt(now);
                emailLogRepositoryPort.save(emailLog);
            }

            case "hard_bounce" -> {
                emailLog.changeStatusTo(EmailStatus.HARD_BOUNCE);
                emailLog.setUpdatedAt(now);
                emailLogRepositoryPort.save(emailLog);
            }

            case "soft_bounce" -> {
                emailLog.changeStatusTo(EmailStatus.SOFT_BOUNCE);
                emailLog.setUpdatedAt(now);
                emailLogRepositoryPort.save(emailLog);
            }

            default -> logger.error("Unknown event type: {}", event);

        }

    }

}
