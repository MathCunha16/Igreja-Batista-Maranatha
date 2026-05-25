package br.com.maranatha.application.impl.auth;

import br.com.maranatha.application.event.auth.PasswordRecoveryEvent;
import br.com.maranatha.application.port.in.auth.ForgotPasswordCommand;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.RecoveryTokenPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.infrastructure.configuration.properties.SecurityProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ForgotPasswordImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private RecoveryTokenPort recoveryTokenPort;

    @Mock
    private SecurityProperties securityProperties;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private ForgotPasswordImpl useCase;

    @Test
    @DisplayName("Should request password recovery successfully and publish event when user exists")
    void shouldRequestPasswordRecoverySuccessfully() {
        // ARRANGE
        String email = "user@example.com";
        ForgotPasswordCommand command = new ForgotPasswordCommand(email);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName("User Test");
        user.setEmail(email);

        when(userRepositoryPort.findByEmail(email)).thenReturn(Optional.of(user));
        when(securityProperties.getFrontendUrl()).thenReturn("http://localhost:3000");
        when(recoveryTokenPort.generateRecoveryToken(user)).thenReturn("mocked-recovery-token");

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(userRepositoryPort, times(1)).findByEmail(email);
        verify(recoveryTokenPort, times(1)).generateRecoveryToken(user);
        verify(securityProperties, times(1)).getFrontendUrl();
        verify(applicationEventPublisher, times(1)).publishEvent(any(PasswordRecoveryEvent.class));
    }

    @Test
    @DisplayName("Should return silently and not publish event when user does not exist")
    void shouldReturnSilentlyWhenUserDoesNotExist() {
        // ARRANGE
        String email = "nonexistent@example.com";
        ForgotPasswordCommand command = new ForgotPasswordCommand(email);

        when(userRepositoryPort.findByEmail(email)).thenReturn(Optional.empty());

        // ACT
        useCase.execute(command);

        // ASSERT
        verify(userRepositoryPort, times(1)).findByEmail(email);
        verifyNoInteractions(recoveryTokenPort);
        verifyNoInteractions(securityProperties);
        verifyNoInteractions(applicationEventPublisher);
    }
}
