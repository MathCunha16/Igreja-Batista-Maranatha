package br.com.maranatha.application.impl.user;

import br.com.maranatha.adapter.in.web.user.dto.UserSummaryResponse;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.user.GetUserSummaryUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.User;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetUserSummaryImpl implements GetUserSummaryUseCase {

    private final UserRepositoryPort userRepositoryPort;

    public GetUserSummaryImpl(UserRepositoryPort userRepositoryPort) {
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true) // make this method 2x faster
    public UserSummaryResponse execute(UUID userId) {
        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        return new UserSummaryResponse(
                user.getId(),
                user.getFullName(),
                user.getRole().name(),
                null //TODO: add avatarURL on user domain in future
        );
    }
}
