package br.com.maranatha.application.port.in.event.ticket;

import br.com.maranatha.domain.model.EventTicket;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface GetAllTicketsByEventUseCase {
    Page<EventTicket> execute(UUID eventId, int page, int size);
}
