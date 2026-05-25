package br.com.maranatha.application.impl.user;

import br.com.maranatha.application.event.user.UserRegisteredEvent;
import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.port.in.user.CreateUserCommand;
import br.com.maranatha.application.port.in.user.CreateUserUseCase;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.UserRole;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreateUserImpl implements CreateUserUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoderPort passwordEncoderPort;
    private final String defaultProfileImageKey;
    private final ApplicationEventPublisher publisher;

    public CreateUserImpl(UserRepositoryPort userRepositoryPort, PasswordEncoderPort passwordEncoderPort, String defaultProfileImageKey, ApplicationEventPublisher publisher) {
        this.userRepositoryPort = userRepositoryPort;
        this.passwordEncoderPort = passwordEncoderPort;
        this.defaultProfileImageKey = defaultProfileImageKey;
        this.publisher = publisher;
    }

    @Override
    @Transactional
    public User execute(CreateUserCommand command) {
        if (userRepositoryPort.existsByEmail(command.email())) {
            throw new ResourceAlreadyExistsException("User", "email", command.email());
        }

        User newUser = new User();
        newUser.setId(UUID.randomUUID());
        newUser.setFullName(command.fullName());
        newUser.setEmail(command.email());
        newUser.setHashedPassword(passwordEncoderPort.encode(command.password()));
        newUser.setProfileImageKey(defaultProfileImageKey); // Standard Profile Image
        newUser.setRole(UserRole.MEMBER); // Standard Role
        newUser.setCreatedAt(LocalDateTime.now());
        User createdUser = userRepositoryPort.save(newUser);
        publisher.publishEvent(new UserRegisteredEvent(createdUser));
        return createdUser;
    }

}
