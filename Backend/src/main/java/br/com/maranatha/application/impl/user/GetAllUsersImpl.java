package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.port.in.user.GetAllUsersUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class GetAllUsersImpl implements GetAllUsersUseCase {

    private final UserRepositoryPort userRepositoryPort;

    public GetAllUsersImpl(UserRepositoryPort userRepositoryPort) {
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> execute(int page, int size) {
        return userRepositoryPort.findAll(page, size);
    }
}
