package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.ForbiddenAccessException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.user.GetUserDetailsUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.User;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetUserDetailsImpl implements GetUserDetailsUseCase {

    private final UserRepositoryPort userRepositoryPort;

    public GetUserDetailsImpl(UserRepositoryPort userRepositoryPort) {
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public User execute(UUID requesterId, UUID targetUserId, boolean isAdmin) {

        boolean isSameUser = requesterId.equals(targetUserId);

        if(!isAdmin && !isSameUser) {
            throw new ForbiddenAccessException("Not allowed to access this user");
        }

        return userRepositoryPort.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", targetUserId));
    }
}
