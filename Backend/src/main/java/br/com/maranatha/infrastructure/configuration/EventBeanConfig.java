package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.event.*;
import br.com.maranatha.application.port.in.event.*;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.application.utils.SlugGeneratorUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventBeanConfig {

    @Bean
    public  GetAllEventsUseCase getAllEventsUseCase(EventRepositoryPort eventRepositoryPort) {
        return new GetAllEventsImpl(eventRepositoryPort);
    }

    @Bean
    public CreateEventUseCase createEventUseCase(EventRepositoryPort eventRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil, SlugGeneratorUtil slugGeneratorUtil) {
        return new CreateEventImpl(
                eventRepositoryPort,
                fileStoragePort,
                fileStorageUtil,
                slugGeneratorUtil
        );
    }

    @Bean
    public GetEventBySlugUseCase getEventBySlugUseCase(EventRepositoryPort eventRepositoryPort){
        return new GetEventBySlugImpl(eventRepositoryPort);
    }

    @Bean
    public GetEventByIdUseCase getEventByIdUseCase(EventRepositoryPort eventRepositoryPort){
        return new GetEventByIdImpl(eventRepositoryPort);
    }

    @Bean
    public DeleteEventUseCase deleteEventUseCase(EventRepositoryPort eventRepositoryPort, RegistrationRepositoryPort registrationRepositoryPort, EventTicketRepositoryPort eventTicketRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        return new DeleteEventImpl(
                eventRepositoryPort,
                registrationRepositoryPort,
                eventTicketRepositoryPort,
                fileStoragePort,
                fileStorageUtil);
    }

    @Bean
    public UpdateEventUseCase updateEventUseCase(EventRepositoryPort eventRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil, SlugGeneratorUtil slugGeneratorUtil) {
        return new UpdateEventImpl(
                eventRepositoryPort,
                fileStoragePort,
                fileStorageUtil,
                slugGeneratorUtil
        );
    }

    @Bean
    public UpdateEventStatusUseCase updateEventStatusUseCase(EventRepositoryPort eventRepositoryPort) {
        return new UpdateEventStatusImpl(eventRepositoryPort);
    }

    @Bean
    public CancelEventUseCase cancelEventUseCase(EventRepositoryPort eventRepositoryPort, EventTicketRepositoryPort eventTicketRepositoryPort, RegistrationRepositoryPort registrationRepositoryPort, BillingRepositoryPort billingRepositoryPort) {
        return new CancelEventImpl(
                eventRepositoryPort,
                eventTicketRepositoryPort,
                registrationRepositoryPort,
                billingRepositoryPort
        );
    }
}