package br.com.maranatha.adapter.in.web.event.registration;

import br.com.maranatha.adapter.in.web.event.registration.dto.CreateRegistrationRequest;
import br.com.maranatha.adapter.in.web.event.registration.dto.RegistrationViewResponse;
import br.com.maranatha.adapter.in.web.event.registration.dto.RegistrationViewResponseWithUserDetails;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationCommand;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationOutput;
import br.com.maranatha.application.port.in.event.registration.RegistrationWithBilling;
import br.com.maranatha.application.port.in.event.registration.RegistrationWithUserDetails;
import br.com.maranatha.domain.model.Registration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface RegistrationWebMapper {

    @Mapping(target = "billingId", ignore = true)
    RegistrationViewResponse toResponse(Registration registration);

    @Mapping(target = "id", source = "registration.id")
    @Mapping(target = "eventId", source = "registration.eventId")
    @Mapping(target = "ticketId", source = "registration.ticketId")
    @Mapping(target = "userId", source = "registration.userId")
    @Mapping(target = "pricePaid", source = "registration.pricePaid")
    @Mapping(target = "status", source = "registration.status")
    @Mapping(target = "checkInTime", source = "registration.checkInTime")
    @Mapping(target = "createdAt", source = "registration.createdAt")
    @Mapping(target = "billingId", source = "billingId")
    RegistrationViewResponseWithUserDetails toResponseWithUserDetails(RegistrationWithUserDetails registrationWithUserDetails);

    @Mapping(target = "id", source = "registration.id")
    @Mapping(target = "eventId", source = "registration.eventId")
    @Mapping(target = "ticketId", source = "registration.ticketId")
    @Mapping(target = "userId", source = "registration.userId")
    @Mapping(target = "pricePaid", source = "registration.pricePaid")
    @Mapping(target = "status", source = "registration.status")
    @Mapping(target = "checkInTime", source = "registration.checkInTime")
    @Mapping(target = "createdAt", source = "registration.createdAt")
    @Mapping(target = "billingId", source = "billingId")
    RegistrationViewResponse toResponse(RegistrationWithBilling registrationWithBilling);

    @Mapping(target = "id", source = "registration.id")
    @Mapping(target = "eventId", source = "registration.eventId")
    @Mapping(target = "ticketId", source = "registration.ticketId")
    @Mapping(target = "userId", source = "registration.userId")
    @Mapping(target = "pricePaid", source = "registration.pricePaid")
    @Mapping(target = "status", source = "registration.status")
    @Mapping(target = "checkInTime", source = "registration.checkInTime")
    @Mapping(target = "createdAt", source = "registration.createdAt")
    @Mapping(target = "billingId", source = "billingId")
    RegistrationViewResponse toResponse(CreateRegistrationOutput output);

    @Mapping(target = "eventId", source = "eventId")
    @Mapping(target = "userId", source = "userId")
    CreateRegistrationCommand toCommand(CreateRegistrationRequest request, UUID eventId, UUID userId);

}
