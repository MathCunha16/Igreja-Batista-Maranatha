package br.com.maranatha.application.port.in.event;

import br.com.maranatha.domain.model.Event;
import org.springframework.data.domain.Page;

public interface GetAllEventsUseCase {
    Page<Event> execute(int page, int size);
}
