package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.user.UpdateUserCommand;
import br.com.maranatha.application.port.in.user.UpdateUserUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.User;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class UpdateUserImpl implements UpdateUserUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoderPort passwordEncoderPort;

    public UpdateUserImpl(UserRepositoryPort userRepositoryPort, PasswordEncoderPort passwordEncoderPort) {
        this.userRepositoryPort = userRepositoryPort;
        this.passwordEncoderPort = passwordEncoderPort;
    }

    @Override
    @Transactional
    public User execute(UpdateUserCommand command) {

        User user = userRepositoryPort.findById(command.requesterId())
                .orElseThrow(() -> new ResourceNotFoundException("User", command.requesterId()));

        if(command.fullName() != null && !command.fullName().isBlank()) user.setFullName(command.fullName());
        if(command.password() != null && !command.password().isBlank()) user.setHashedPassword(passwordEncoderPort.encode(command.password()));
        if(command.phone() != null && !command.phone().isBlank()) user.setPhone(command.phone());

        if (command.email() != null && !command.email().isBlank()) {
            if (!command.email().equals(user.getEmail())) {
                if (userRepositoryPort.existsByEmail(command.email())) {
                    throw new ResourceAlreadyExistsException("User", "email", command.email());
                }
                user.setEmail(command.email());
            }
        }

        if (command.cpf() != null && !command.cpf().isBlank()) {
            if (user.getCpf() != null && !user.getCpf().isBlank() && !user.getCpf().equals(command.cpf())) {
                throw new BusinessRuleException("CPF cannot be updated once defined.");
            }

            if ((user.getCpf() == null || user.getCpf().isBlank()) && userRepositoryPort.existsByCpf(command.cpf())) {
                throw new ResourceAlreadyExistsException("User", "cpf", command.cpf());
            }

            user.setCpf(command.cpf());
        }

        user.setUpdatedAt(LocalDateTime.now());
        return userRepositoryPort.save(user);
    }
}
