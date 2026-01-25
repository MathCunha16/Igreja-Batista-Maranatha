package br.com.maranatha.application.port.in.user;

import br.com.maranatha.domain.model.User;

import java.util.UUID;

public interface GetUserSummaryUseCase {
    User execute(UUID userId);
}
