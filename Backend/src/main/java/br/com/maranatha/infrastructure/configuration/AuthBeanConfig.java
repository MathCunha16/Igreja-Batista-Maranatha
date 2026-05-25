package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.auth.*;
import br.com.maranatha.application.port.in.auth.*;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.application.port.out.persistence.RefreshTokenRepositoryPort;
import br.com.maranatha.application.port.out.security.RecoveryTokenPort;
import br.com.maranatha.application.port.out.security.TokenManagementPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.infrastructure.configuration.properties.SecurityProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthBeanConfig {

    @Bean
    public LoginUseCase loginUseCase(
            UserRepositoryPort userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenManagementPort tokenManagement,
            RefreshTokenRepositoryPort refreshTokenRepository
    ) {
        return new LoginImpl(
                userRepository,
                passwordEncoder,
                tokenManagement,
                refreshTokenRepository
        );
    }

    @Bean
    public RefreshTokenUseCase refreshTokenUseCase(
            RefreshTokenRepositoryPort refreshTokenRepository,
            TokenManagementPort tokenManagement,
            UserRepositoryPort userRepository
    ) {
        return new RefreshTokenImpl(
                refreshTokenRepository,
                tokenManagement,
                userRepository
        );
    }

    @Bean
    public LogoutUseCase logoutUseCase(RefreshTokenRepositoryPort refreshTokenRepository) {
        return new LogoutImpl(refreshTokenRepository);
    }

    @Bean
    public ForgotPasswordUseCase forgotPasswordUseCase(UserRepositoryPort userRepository, RecoveryTokenPort recoveryTokenPort, SecurityProperties securityProperties, ApplicationEventPublisher applicationEventPublisher) {
        return new ForgotPasswordImpl(
                userRepository,
                recoveryTokenPort,
                securityProperties,
                applicationEventPublisher
        );
    }

    @Bean
    public ResetPasswordUseCase resetPasswordUseCase(UserRepositoryPort userRepository, RecoveryTokenPort recoveryTokenPort, PasswordEncoderPort passwordEncoderPort) {
        return new ResetPasswordImpl(
                userRepository,
                recoveryTokenPort,
                passwordEncoderPort
        );
    }
}
