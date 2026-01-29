package br.com.maranatha.application.impl.prayer;

import br.com.maranatha.application.exception.ForbiddenAccessException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.prayer.UpdatePrayerStatusCommand;
import br.com.maranatha.application.port.in.prayer.UpdatePrayerStatusUseCase;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
import org.springframework.transaction.annotation.Transactional;

public class UpdatePrayerStatusImpl implements UpdatePrayerStatusUseCase {

    private final PrayerRequestRepositoryPort repositoryPort;

    public UpdatePrayerStatusImpl(PrayerRequestRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    @Transactional
    public PrayerRequest execute(UpdatePrayerStatusCommand command) {

        if (!command.isAdmin()) {
            throw new ForbiddenAccessException("Only administrators can update the prayer status.");
        }

        PrayerRequest existingRequest = repositoryPort.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("Prayer Request", command.id().toString()));

        existingRequest.setStatus(command.status());
        repositoryPort.save(existingRequest);
        return existingRequest;
    }
}
