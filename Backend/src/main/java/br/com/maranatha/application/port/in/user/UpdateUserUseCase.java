package br.com.maranatha.application.port.in.user;

import br.com.maranatha.domain.model.User;

public interface UpdateUserUseCase {
    User execute(UpdateUserCommand command);
}
