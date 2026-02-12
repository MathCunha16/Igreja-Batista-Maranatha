package br.com.maranatha.application.impl.prayer;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.port.in.prayer.CreatePrayerCommand;
import br.com.maranatha.application.port.in.prayer.CreatePrayerRequestUseCase;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
import br.com.maranatha.domain.model.enums.PrayerStatus;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreatePrayerRequestImpl implements CreatePrayerRequestUseCase {

    private final PrayerRequestRepositoryPort repositoryPort;

    public CreatePrayerRequestImpl(PrayerRequestRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    @Transactional
    public PrayerRequest execute(CreatePrayerCommand command) {

        PrayerRequest prayerRequest = new PrayerRequest();

        prayerRequest.setId(UUID.randomUUID());
        prayerRequest.setCreatedAt(LocalDateTime.now());
        prayerRequest.setStatus(PrayerStatus.RECEIVED);
        prayerRequest.setRequestText(command.text());
        prayerRequest.setPrivate(command.isPrivate());
        prayerRequest.setAnonymous(command.isAnonymous());
        prayerRequest.setUserId(command.loggedUserId());
        prayerRequest.setAuthorName(resolveAuthorName(command));

        return repositoryPort.save(prayerRequest);
    }

    // Helper method
    private String resolveAuthorName(CreatePrayerCommand command) {
        // If a user is logged, the 'manual' name is ignored or null
        if (command.loggedUserId() != null) {
            return null;
        }

        // If is anonymous, there is no name
        if (command.isAnonymous()) {
            return null;
        }

        // if arrives here: It is a guest, and it is non-anonymous -> Validation Required
        if (command.authorName() == null || command.authorName().isBlank()) {
            throw new BusinessRuleException("Author name is required for non-anonymous guest requests.");
        }

        return command.authorName();
    }
}
