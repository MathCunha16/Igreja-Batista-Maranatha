package br.com.maranatha.application.impl.prayer;

import br.com.maranatha.application.port.in.prayer.ListUserRequestsUseCase;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class ListUserRequestsImpl implements ListUserRequestsUseCase {

    private final PrayerRequestRepositoryPort repositoryPort;

    public ListUserRequestsImpl(PrayerRequestRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrayerRequest> execute(UUID userId, int page, int size) {
        return repositoryPort.findAllByUserId(userId, page, size);
    }
}
