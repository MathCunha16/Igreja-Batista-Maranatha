package br.com.maranatha.application.port.in.user;

import br.com.maranatha.domain.model.User;
import org.springframework.data.domain.Page;

public interface SearchUsersUseCase {
    Page<User> execute(SearchUsersQuery query);
}
