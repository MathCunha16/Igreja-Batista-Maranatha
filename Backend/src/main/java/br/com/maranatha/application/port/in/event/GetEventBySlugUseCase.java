package br.com.maranatha.application.port.in.event;

import br.com.maranatha.domain.model.Event;

public interface GetEventBySlugUseCase {
    Event execute(String slug);
}
