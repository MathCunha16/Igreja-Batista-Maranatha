package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.GetMinistryByIdUseCase;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetMinistryByIdImpl implements GetMinistryByIdUseCase {

    private final MinistryRepositoryPort ministryRepositoryPort;

    public GetMinistryByIdImpl(MinistryRepositoryPort ministryRepositoryPort) {
        this.ministryRepositoryPort = ministryRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Ministry execute(UUID id) {
        return ministryRepositoryPort.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Ministry", id));
    }
}
