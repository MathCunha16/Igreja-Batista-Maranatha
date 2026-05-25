package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.email.ProcessEmailWebhookImpl;
import br.com.maranatha.application.port.in.email.ProcessEmailWebhookUseCase;
import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmailBeanConfig {

    @Bean
    public ProcessEmailWebhookUseCase processEmailWebhookUseCase(EmailLogRepositoryPort emailLogRepositoryPort){
        return new ProcessEmailWebhookImpl(emailLogRepositoryPort);
    }
}
