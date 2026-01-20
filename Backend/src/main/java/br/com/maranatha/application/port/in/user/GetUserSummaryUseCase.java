package br.com.maranatha.application.port.in.user;

import br.com.maranatha.adapter.in.web.user.dto.UserSummaryResponse;

import java.util.UUID;

public interface GetUserSummaryUseCase {
    UserSummaryResponse execute(UUID userId);
}
