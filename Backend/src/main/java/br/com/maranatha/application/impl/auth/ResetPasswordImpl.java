package br.com.maranatha.application.impl.auth;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.auth.ResetPasswordCommand;
import br.com.maranatha.application.port.in.auth.ResetPasswordUseCase;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.application.port.out.security.RecoveryTokenPort;
import br.com.maranatha.domain.model.User;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class ResetPasswordImpl implements ResetPasswordUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final RecoveryTokenPort recoveryTokenPort;
    private final PasswordEncoderPort passwordEncoder;

    public ResetPasswordImpl(UserRepositoryPort userRepositoryPort, RecoveryTokenPort recoveryTokenPort, PasswordEncoderPort passwordEncoder) {
        this.userRepositoryPort = userRepositoryPort;
        this.recoveryTokenPort = recoveryTokenPort;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void execute(ResetPasswordCommand command) {
        UUID userId = recoveryTokenPort.extractUserId(command.token());

        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        recoveryTokenPort.validateRecoveryToken(command.token(), user);

        String newHashedPassword = passwordEncoder.encode(command.newPassword());
        user.setHashedPassword(newHashedPassword);
        user.setUpdatedAt(LocalDateTime.now());
        userRepositoryPort.save(user);
    }
}
