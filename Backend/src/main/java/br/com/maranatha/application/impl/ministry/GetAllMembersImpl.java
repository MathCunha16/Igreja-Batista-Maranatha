package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.GetAllMembersUseCase;
import br.com.maranatha.application.port.in.ministry.MinistryMemberOutput;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetAllMembersImpl implements GetAllMembersUseCase {

    private final MinistryRepositoryPort ministryRepositoryPort;

    public GetAllMembersImpl(MinistryRepositoryPort ministryRepositoryPort) {
        this.ministryRepositoryPort = ministryRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MinistryMemberOutput> execute(UUID ministryId, int page, int size) {

        if (!ministryRepositoryPort.existsById(ministryId)) {
            throw new ResourceNotFoundException("Ministry", ministryId);
        }
        return ministryRepositoryPort.findMembersByMinistryId(ministryId, page, size);
    }
}
