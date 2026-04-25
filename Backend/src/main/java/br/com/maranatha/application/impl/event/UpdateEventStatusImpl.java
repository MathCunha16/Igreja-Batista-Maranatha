package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.UpdateEventStatusCommand;
import br.com.maranatha.application.port.in.event.UpdateEventStatusUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.domain.model.Event;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class UpdateEventStatusImpl implements UpdateEventStatusUseCase {

    private final EventRepositoryPort eventRepositoryPort;

    public UpdateEventStatusImpl(EventRepositoryPort eventRepositoryPort) {
        this.eventRepositoryPort = eventRepositoryPort;
    }

    @Override
    @Transactional
    public Event execute(UpdateEventStatusCommand command) {
        Event event = eventRepositoryPort.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("Event", command.id()));

        event.setActive(command.active());
        event.setUpdatedAt(LocalDateTime.now());
        return eventRepositoryPort.save(event);
    }
}
