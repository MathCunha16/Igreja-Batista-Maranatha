package br.com.maranatha.application.impl.auth;

import br.com.maranatha.application.event.auth.PasswordRecoveryEvent;
import br.com.maranatha.application.port.in.auth.ForgotPasswordCommand;
import br.com.maranatha.application.port.in.auth.ForgotPasswordUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.RecoveryTokenPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.infrastructure.configuration.properties.SecurityProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

public class ForgotPasswordImpl implements ForgotPasswordUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final RecoveryTokenPort recoveryTokenPort;
    private final SecurityProperties securityProperties;
    private final ApplicationEventPublisher applicationEventPublisher;

    private static final String FRONTEND_URI_PATH = "redefinir-senha";

    public ForgotPasswordImpl(UserRepositoryPort userRepositoryPort, RecoveryTokenPort recoveryTokenPort, SecurityProperties securityProperties, ApplicationEventPublisher applicationEventPublisher) {
        this.userRepositoryPort = userRepositoryPort;
        this.recoveryTokenPort = recoveryTokenPort;
        this.securityProperties = securityProperties;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    @Transactional
    public void execute(ForgotPasswordCommand command) {
        User user = userRepositoryPort.findByEmail(command.email())
                .orElse(null);

        if (user == null) {
            return; // We don't want to leak information about non-existing users
        }

        String recoveryLink = String.format("%s/%s?token=%s",
                securityProperties.getFrontendUrl(),
                FRONTEND_URI_PATH,
                recoveryTokenPort.generateRecoveryToken(user)
        );

        applicationEventPublisher.publishEvent(new PasswordRecoveryEvent(
                user.getFullName(),
                user.getEmail(),
                recoveryLink
        ));
    }

}
