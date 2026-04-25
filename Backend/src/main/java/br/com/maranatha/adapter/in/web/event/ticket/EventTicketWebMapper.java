package br.com.maranatha.adapter.in.web.event.ticket;

import br.com.maranatha.adapter.in.web.event.ticket.dto.CreateEventTicketRequest;
import br.com.maranatha.adapter.in.web.event.ticket.dto.EventTicketViewResponse;
import br.com.maranatha.adapter.in.web.event.ticket.dto.UpdateEventTicketRequest;
import br.com.maranatha.application.port.in.event.ticket.CreateEventTicketCommand;
import br.com.maranatha.application.port.in.event.ticket.UpdateEventTicketCommand;
import br.com.maranatha.domain.model.EventTicket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface EventTicketWebMapper {

    @Mapping(target = "isSoldOut", expression = "java(eventTicket.getQuantitySold() >= eventTicket.getQuantityTotal())")
    @Mapping(target = "isAvailable", expression = "java(eventTicket.isActive() && eventTicket.getQuantitySold() < eventTicket.getQuantityTotal())")
    EventTicketViewResponse toResponse(EventTicket eventTicket);

    @Mapping(target = "eventId", source = "eventId")
    CreateEventTicketCommand toCommand(CreateEventTicketRequest request, UUID eventId);

    @Mapping(target = "eventId", source = "eventId")
    @Mapping(target = "id", source = "id")
    UpdateEventTicketCommand toUpdateCommand(UpdateEventTicketRequest request, UUID eventId, UUID id);
}
