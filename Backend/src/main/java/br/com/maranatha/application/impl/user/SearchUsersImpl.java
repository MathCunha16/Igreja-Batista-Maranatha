package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.port.in.user.SearchUsersQuery;
import br.com.maranatha.application.port.in.user.SearchUsersUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class SearchUsersImpl implements SearchUsersUseCase {

    private final UserRepositoryPort userRepositoryPort;

    public SearchUsersImpl(UserRepositoryPort userRepositoryPort) {
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> execute(SearchUsersQuery query) {
        return userRepositoryPort.search(
                query.searchTerm(),
                query.page(),
                query.size()
        );
    }
}