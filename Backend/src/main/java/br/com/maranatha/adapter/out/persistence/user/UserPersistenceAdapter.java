package br.com.maranatha.adapter.out.persistence.user;

import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final SpringDataUserRepository springDataUserRepository;
    private final UserMapper userMapper;

    public UserPersistenceAdapter(SpringDataUserRepository springDataUserRepository, UserMapper userMapper) {
        this.springDataUserRepository = springDataUserRepository;
        this.userMapper = userMapper;
    }

    @Override
    public User save(User user) {
        UserEntity entity = userMapper.toEntity(user);
        UserEntity savedEntity = springDataUserRepository.save(entity);
        return userMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return springDataUserRepository.findById(id).map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return springDataUserRepository.findByEmail(email).map(userMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return springDataUserRepository.existsByEmail(email);
    }

    @Override
    public boolean existsById(UUID id) {
        return springDataUserRepository.existsById(id);
    }

    @Override
    public boolean existsByCpf(String cpf) {
        return springDataUserRepository.existsByCpf(cpf);
    }

    @Override
    public Optional<User> findByAsaasCustomerId(String asaasCustomerId) {
        return springDataUserRepository.findByAsaasCustomerId(asaasCustomerId).map(userMapper::toDomain);
    }

    @Override
    public List<User> findAll(String fullName) {
        return List.of();
    }
}
