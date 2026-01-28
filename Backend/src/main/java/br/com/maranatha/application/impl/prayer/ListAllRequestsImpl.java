package br.com.maranatha.application.impl.prayer;

import br.com.maranatha.application.port.in.prayer.ListAllRequestsUseCase;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class ListAllRequestsImpl implements ListAllRequestsUseCase {

    private final PrayerRequestRepositoryPort repositoryPort;

    public ListAllRequestsImpl(PrayerRequestRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrayerRequest> execute(int page, int size) {
        return repositoryPort.findAll(page, size);
    }

}
