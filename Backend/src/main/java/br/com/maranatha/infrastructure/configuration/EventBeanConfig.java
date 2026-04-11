package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.event.CreateEventImpl;
import br.com.maranatha.application.impl.event.GetAllEventsImpl;
import br.com.maranatha.application.impl.event.GetEventByIdImpl;
import br.com.maranatha.application.impl.event.GetEventBySlugImpl;
import br.com.maranatha.application.port.in.event.CreateEventUseCase;
import br.com.maranatha.application.port.in.event.GetAllEventsUseCase;
import br.com.maranatha.application.port.in.event.GetEventByIdUseCase;
import br.com.maranatha.application.port.in.event.GetEventBySlugUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.application.utils.SlugGeneratorUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventBeanConfig {

    @Bean
    GetAllEventsUseCase getAllEventsUseCase(EventRepositoryPort eventRepositoryPort) {
        return new GetAllEventsImpl(eventRepositoryPort);
    }

    @Bean
    CreateEventUseCase createEventUseCase(EventRepositoryPort eventRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil, SlugGeneratorUtil slugGeneratorUtil) {
        return new CreateEventImpl(
                eventRepositoryPort,
                fileStoragePort,
                fileStorageUtil,
                slugGeneratorUtil
        );
    }

    @Bean
    GetEventBySlugUseCase getEventBySlugUseCase(EventRepositoryPort eventRepositoryPort){
        return new GetEventBySlugImpl(eventRepositoryPort);
    }

    @Bean
    GetEventByIdUseCase getEventByIdUseCase(EventRepositoryPort eventRepositoryPort){
        return new GetEventByIdImpl(eventRepositoryPort);
    }
}
