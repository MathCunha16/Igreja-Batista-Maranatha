package br.com.maranatha.adapter.out.persistence.event.ticket;

import br.com.maranatha.domain.model.EventTicket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventTicketMapper {

    @Mapping(target = "event.id", source = "eventId")
    EventTicketEntity toEntity(EventTicket domain);

    @Mapping(target = "eventId", source = "event.id")
    EventTicket toDomain(EventTicketEntity entity);
}
