package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.port.in.ministry.GetAllMinistriesUseCase;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class GetAllMinistriesImpl implements GetAllMinistriesUseCase {

    private final MinistryRepositoryPort ministryRepositoryPort;

    public GetAllMinistriesImpl(MinistryRepositoryPort ministryRepositoryPort) {
        this.ministryRepositoryPort = ministryRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Ministry> execute(int page, int size) {
        return ministryRepositoryPort.findAll(page, size);
    }
}
