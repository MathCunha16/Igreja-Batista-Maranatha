package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.event.GetAllEventsImpl;
import br.com.maranatha.application.port.in.event.GetAllEventsUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventBeanConfig {

    @Bean
    GetAllEventsUseCase getAllEventsUseCase(EventRepositoryPort eventRepositoryPort) {
        return new GetAllEventsImpl(eventRepositoryPort);
    }
}
