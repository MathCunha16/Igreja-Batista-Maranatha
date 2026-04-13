package br.com.maranatha.application.port.in.event.ticket;

import br.com.maranatha.domain.model.EventTicket;

public interface UpdateEventTicketUseCase {
    EventTicket execute(UpdateEventTicketCommand command);
}
