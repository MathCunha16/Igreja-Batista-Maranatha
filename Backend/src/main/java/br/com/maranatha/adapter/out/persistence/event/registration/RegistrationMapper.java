package br.com.maranatha.adapter.out.persistence.event.registration;

import br.com.maranatha.domain.model.Registration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RegistrationMapper {

    @Mapping(target = "event.id", source = "eventId")
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "ticket.id", source = "ticketId")
    RegistrationEntity toEntity(Registration registration);

    @Mapping(target = "eventId", source = "event.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "ticketId", source = "ticket.id")
    Registration toDomain(RegistrationEntity registrationEntity);
}
