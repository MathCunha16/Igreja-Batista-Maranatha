package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.User;
import org.springframework.data.domain.Page;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(UUID id);

    List<User> findAllById(List<UUID> ids);

    Page<User> findAll(int page, int size);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsById(UUID id);

    boolean existsByCpf(String cpf);

    Optional<User> findByAsaasCustomerId(String asaasCustomerId);

    Page<User> search(String query, int page, int size);
}
