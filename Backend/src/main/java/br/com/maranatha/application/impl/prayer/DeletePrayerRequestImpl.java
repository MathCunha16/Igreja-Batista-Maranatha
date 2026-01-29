package br.com.maranatha.application.impl.prayer;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.prayer.DeletePrayerUseCase;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

public class DeletePrayerRequestImpl implements DeletePrayerUseCase {

    private final PrayerRequestRepositoryPort repositoryPort;

    public DeletePrayerRequestImpl(PrayerRequestRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    @Transactional
    public void execute(UUID prayerRequestId, UUID loggedUserId, boolean isAdmin) {

        PrayerRequest prayerRequest = repositoryPort.findById(prayerRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Prayer Request", prayerRequestId));

        boolean isOwner = prayerRequest.getUserId() != null && prayerRequest.getUserId().equals(loggedUserId);

        if(!isOwner && !isAdmin){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to delete this prayer request");
        }

        repositoryPort.deleteById(prayerRequestId);
    }
}
