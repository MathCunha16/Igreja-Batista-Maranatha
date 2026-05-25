package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.enums.EmailStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailLogRepositoryPort {
    void save(EmailLog emailLog);

    void delete(UUID emailLogId);

    Optional<EmailLog> findById(UUID emailLogId);

    List<EmailLog> findAllByStatusAndAttemptsLessThan(EmailStatus status, int limit, int maxAttempts);
}
