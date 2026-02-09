package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.GetAllByUserIdUseCase;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetAllByUserIdImpl implements GetAllByUserIdUseCase {

    private final MinistryRepositoryPort ministryRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    public GetAllByUserIdImpl(MinistryRepositoryPort ministryRepositoryPort, UserRepositoryPort userRepositoryPort) {
        this.ministryRepositoryPort = ministryRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    @Transactional (readOnly = true)
    public Page<Ministry> execute(UUID userId, int page, int size) {

        if(!userRepositoryPort.existsById(userId)){
            throw new ResourceNotFoundException("User", userId);
        }

        return ministryRepositoryPort.findByMemberUserId(userId, page, size);
    }
}
