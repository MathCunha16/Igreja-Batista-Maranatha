package br.com.maranatha.application.impl.prayer;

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
    public void execute(CreatePrayerCommand command) {

        PrayerRequest prayerRequest = new PrayerRequest();

        prayerRequest.setId(UUID.randomUUID());
        prayerRequest.setCreatedAt(LocalDateTime.now());
        prayerRequest.setStatus(PrayerStatus.RECEIVED);
        prayerRequest.setRequestText(command.text());
        prayerRequest.setPrivate(command.isPrivate());
        prayerRequest.setAnonymous(command.isAnonymous());

        if (command.loggedUserId() != null) {
            // --- Logged user ---
            prayerRequest.setUserId(command.loggedUserId());
            prayerRequest.setAuthorName(null);

        } else {
            // --- Guest ---
            prayerRequest.setUserId(null);

            if (command.isAnonymous()) {
                prayerRequest.setAuthorName(null);
            } else {
                prayerRequest.setAuthorName(command.authorName());
            }
        }

        repositoryPort.save(prayerRequest);
    }

}
