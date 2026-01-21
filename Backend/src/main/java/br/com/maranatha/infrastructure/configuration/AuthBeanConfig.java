package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.auth.LoginImpl;
import br.com.maranatha.application.impl.auth.LogoutImpl;
import br.com.maranatha.application.impl.auth.RefreshTokenImpl;
import br.com.maranatha.application.port.in.auth.LoginUseCase;
import br.com.maranatha.application.port.in.auth.LogoutUseCase;
import br.com.maranatha.application.port.in.auth.RefreshTokenUseCase;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.application.port.out.persistence.RefreshTokenRepositoryPort;
import br.com.maranatha.application.port.out.security.TokenManagementPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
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
    public LogoutUseCase logoutUseCase(RefreshTokenRepositoryPort refreshTokenRepository){
        return new LogoutImpl(refreshTokenRepository);
    }
}
