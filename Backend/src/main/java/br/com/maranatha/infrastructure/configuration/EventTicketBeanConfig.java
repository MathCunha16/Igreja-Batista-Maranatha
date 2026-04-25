package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.event.ticket.*;
import br.com.maranatha.application.port.in.event.ticket.*;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventTicketBeanConfig {

    @Bean
    public CreateEventTicketUseCase createEventTicketUseCase(EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        return new CreateEventTicketImpl(
                eventTicketRepositoryPort,
                eventRepositoryPort
        );
    }

    @Bean
    public GetAllTicketsByEventUseCase getAllTicketsByEventUseCase(EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        return new GetAllTicketsByEventImpl(
                eventTicketRepositoryPort,
                eventRepositoryPort
        );
    }

    @Bean
    public GetTicketByIdAndEventIdUseCase getTicketByIdAndEventIdUseCase (EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        return new GetTicketByIdAndEventIdImpl(
                eventTicketRepositoryPort,
                eventRepositoryPort
        );
    }

    @Bean
    public DeactivateEventTicketUseCase deactivateEventTicketUseCase(EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        return new DeactivateEventTicketImpl(
                eventTicketRepositoryPort,
                eventRepositoryPort
        );
    }

    @Bean
    public UpdateEventTicketUseCase updateEventTicketUseCase(EventTicketRepositoryPort eventTicketRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        return new UpdateEventTicketImpl(
                eventTicketRepositoryPort,
                eventRepositoryPort
        );
    }
}
