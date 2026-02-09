package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsById(UUID id);

    boolean existsByCpf(String cpf);

    Optional<User> findByAsaasCustomerId(String asaasCustomerId);

    // TODO: add pagination in the future
    List<User> findAll(String fullName);
}
