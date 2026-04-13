package br.com.maranatha.application.port.in.event.ticket;

import br.com.maranatha.domain.model.EventTicket;

import java.util.UUID;

public interface GetTicketByIdAndEventIdUseCase {
    EventTicket execute(UUID id, UUID eventId);
}
