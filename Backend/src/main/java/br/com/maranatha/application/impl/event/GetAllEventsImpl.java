package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.port.in.event.GetAllEventsUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.domain.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class GetAllEventsImpl implements GetAllEventsUseCase {

    private final EventRepositoryPort eventRepositoryPort;

    public GetAllEventsImpl(EventRepositoryPort eventRepositoryPort) {
        this.eventRepositoryPort = eventRepositoryPort;
    }

    @Transactional(readOnly = true)
    @Override
    public Page<Event> execute(int page, int size){
        return eventRepositoryPort.findAll(page, size);
    }
}
