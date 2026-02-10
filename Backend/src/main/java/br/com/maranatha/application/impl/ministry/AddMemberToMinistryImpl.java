package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.AddMemberToMinistryUseCase;
import br.com.maranatha.application.port.in.ministry.AddMembersToMinistryCommand;
import br.com.maranatha.application.port.in.ministry.NewMinistryMemberInput;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import br.com.maranatha.domain.model.MinistryMember;
import br.com.maranatha.domain.model.User;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class AddMemberToMinistryImpl implements AddMemberToMinistryUseCase {

    private final MinistryRepositoryPort ministryRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    public AddMemberToMinistryImpl(MinistryRepositoryPort ministryRepositoryPort, UserRepositoryPort userRepositoryPort) {
        this.ministryRepositoryPort = ministryRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(AddMembersToMinistryCommand command) {

        Ministry ministry = ministryRepositoryPort.findById(command.ministryId())
                .orElseThrow(() -> new ResourceNotFoundException("Ministry", command.ministryId()));

        Set<UUID> userIds = new HashSet<>();
        List<UUID> duplicates = command.members().stream()
                .map(NewMinistryMemberInput::userId)
                .filter(id -> !userIds.add(id))
                .distinct()
                .toList();

        if (!duplicates.isEmpty()) {
            throw new IllegalArgumentException("Duplicate userIds in request: " + duplicates);
        }

        List<User> foundUsers = userRepositoryPort.findAllById(userIds.stream().toList());

        if (foundUsers.size() != userIds.size()) {
            Set<UUID> foundIds = foundUsers.stream()
                    .map(User::getId)
                    .collect(Collectors.toSet());

            List<UUID> missingIds = userIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();

            throw new ResourceNotFoundException("User", missingIds);
        }

        userIds.forEach(userId -> {
            if (ministry.isMember(userId)) {
                throw new ResourceAlreadyExistsException("Ministry", "Member", userId);
            }
        });

        LocalDateTime now = LocalDateTime.now();

        command.members().forEach(input ->
                ministry.addMember(new MinistryMember(
                        command.ministryId(),
                        input.userId(),
                        input.role(),
                        now,
                        now
                ))
        );

        ministryRepositoryPort.save(ministry);
    }

}
