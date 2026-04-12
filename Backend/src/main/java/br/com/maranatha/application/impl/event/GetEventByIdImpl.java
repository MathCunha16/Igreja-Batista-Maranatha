package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.GetEventByIdUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.domain.model.Event;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetEventByIdImpl implements GetEventByIdUseCase {

    private final EventRepositoryPort eventRepositoryPort;

    public GetEventByIdImpl(EventRepositoryPort eventRepositoryPort) {
        this.eventRepositoryPort = eventRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Event execute(UUID id) {
        return eventRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
    }
}
