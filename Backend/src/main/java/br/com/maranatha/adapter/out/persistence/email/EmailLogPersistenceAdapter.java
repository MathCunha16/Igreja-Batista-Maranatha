package br.com.maranatha.adapter.out.persistence.email;

import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.enums.EmailStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class EmailLogPersistenceAdapter implements EmailLogRepositoryPort {

    private final EmailLogMapper mapper;
    private final SpringDataEmailLogRepository springDataEmailLogRepository;

    public EmailLogPersistenceAdapter(EmailLogMapper mapper, SpringDataEmailLogRepository springDataEmailLogRepository) {
        this.mapper = mapper;
        this.springDataEmailLogRepository = springDataEmailLogRepository;
    }

    @Override
    public void save(EmailLog emailLog) {
        springDataEmailLogRepository.save(mapper.toEntity(emailLog));
    }

    @Override
    public void delete(UUID emailLogId) {
        springDataEmailLogRepository.deleteById(emailLogId);
    }

    @Override
    public Optional<EmailLog> findById(UUID emailLogId) {
        Optional<EmailLogEntity> entity = springDataEmailLogRepository.findById(emailLogId);
        return entity.map(mapper::toDomain);
    }

    @Override
    public List<EmailLog> findAllByStatusAndAttemptsLessThan(EmailStatus status, int limit, int maxAttempts) {
        Pageable pageable = PageRequest.of(0, limit);
        List<EmailLogEntity> entities = springDataEmailLogRepository.findAllByStatusAndAttemptsLessThan(status, maxAttempts, pageable);
        return entities.stream()
                .map(mapper::toDomain)
                .toList();
    }
}
