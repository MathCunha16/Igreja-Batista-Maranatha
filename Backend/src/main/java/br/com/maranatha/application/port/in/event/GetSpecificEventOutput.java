package br.com.maranatha.application.port.in.event;

import br.com.maranatha.domain.model.Event;

import java.util.UUID;

public record GetEventByIdOutput(
        Event event,
        UUID linkedAlbumId
) {
}
