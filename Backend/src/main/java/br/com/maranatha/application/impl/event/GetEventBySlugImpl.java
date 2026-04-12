package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.GetEventBySlugUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.domain.model.Event;
import org.springframework.transaction.annotation.Transactional;

public class GetEventBySlugImpl implements GetEventBySlugUseCase {

    private final EventRepositoryPort eventRepositoryPort;

    public GetEventBySlugImpl(EventRepositoryPort eventRepositoryPort) {
        this.eventRepositoryPort = eventRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Event execute(String slug) {
        return eventRepositoryPort.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Event", slug));
    }
}
