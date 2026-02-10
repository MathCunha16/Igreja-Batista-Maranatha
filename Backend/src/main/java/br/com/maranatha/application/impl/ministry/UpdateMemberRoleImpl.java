package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.UpdateMemberRoleCommand;
import br.com.maranatha.application.port.in.ministry.UpdateMemberRoleUseCase;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import org.springframework.transaction.annotation.Transactional;

public class UpdateMemberRoleImpl implements UpdateMemberRoleUseCase {

    private final MinistryRepositoryPort ministryRepositoryPort;

    public UpdateMemberRoleImpl(MinistryRepositoryPort ministryRepositoryPort) {
        this.ministryRepositoryPort = ministryRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(UpdateMemberRoleCommand command) {
        Ministry ministry = ministryRepositoryPort.findById(command.ministryId())
                .orElseThrow(() -> new ResourceNotFoundException("Ministry", command.ministryId()));
        ministry.updateMemberRole(command.memberId(), command.role());
        ministryRepositoryPort.save(ministry);
    }
}
