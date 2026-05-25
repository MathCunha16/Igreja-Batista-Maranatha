package br.com.maranatha.adapter.out.persistence.email;

import br.com.maranatha.domain.model.enums.EmailStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataEmailLogRepository extends JpaRepository<EmailLogEntity, UUID> {
    List<EmailLogEntity> findAllByStatusAndAttemptsLessThan(EmailStatus status, int attemptsIsLessThan, Pageable pageable);
}
