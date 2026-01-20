package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.user.CreateUserImpl;
import br.com.maranatha.application.impl.user.GetUserSummaryImpl;
import br.com.maranatha.application.port.in.user.CreateUserUseCase;
import br.com.maranatha.application.port.in.user.GetUserSummaryUseCase;
import br.com.maranatha.application.port.out.PasswordEncoderPort;
import br.com.maranatha.application.port.out.UserRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserBeanConfig {

    @Bean
    public CreateUserUseCase createUserUseCase(
            UserRepositoryPort userRepositoryPort,
            PasswordEncoderPort passwordEncoderPort
    ) {
        return new CreateUserImpl(userRepositoryPort, passwordEncoderPort);
    }

    @Bean
    public GetUserSummaryUseCase getUserSummaryUseCase(UserRepositoryPort userRepositoryPort){
        return new GetUserSummaryImpl(userRepositoryPort);
    }
}
