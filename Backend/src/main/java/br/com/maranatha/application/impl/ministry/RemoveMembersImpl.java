package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.RemoveMembersCommand;
import br.com.maranatha.application.port.in.ministry.RemoveMembersUseCase;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class RemoveMembersImpl implements RemoveMembersUseCase {

    private final MinistryRepositoryPort ministryRepositoryPort;

    public RemoveMembersImpl(MinistryRepositoryPort ministryRepositoryPort) {
        this.ministryRepositoryPort = ministryRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(RemoveMembersCommand command) {

        Ministry ministry = ministryRepositoryPort.findById(command.ministryId())
                .orElseThrow(() -> new ResourceNotFoundException("Ministry", command.ministryId()));

        if (command.membersIds() == null || command.membersIds().isEmpty()) {
            throw new BusinessRuleException("List of members to remove cannot be empty");
        }

        for (UUID idToRemove : command.membersIds()) {
            if (!ministry.isMember(idToRemove)) {
                throw new ResourceNotFoundException("User/Member", idToRemove);
            }
        }

        ministry.removeMembers(command.membersIds());
        ministryRepositoryPort.save(ministry);
    }
}
