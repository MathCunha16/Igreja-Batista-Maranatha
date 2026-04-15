package br.com.maranatha.adapter.in.web.event.registration;

import br.com.maranatha.adapter.in.web.event.registration.dto.CreateRegistrationRequest;
import br.com.maranatha.adapter.in.web.event.registration.dto.RegistrationViewResponse;
import br.com.maranatha.application.port.in.event.registration.CreateRegistrationCommand;
import br.com.maranatha.domain.model.Registration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface RegistrationWebMapper {

    @Mapping(target = "isPaid", expression = "java(registration.getStatus() == br.com.maranatha.domain.model.enums.PaymentStatus.PAID)")
    @Mapping(target = "isCanceled", expression = "java(registration.getStatus() == br.com.maranatha.domain.model.enums.PaymentStatus.CANCELED || registration.getStatus() == br.com.maranatha.domain.model.enums.PaymentStatus.REFUNDED)")
    @Mapping(target = "isCheckedIn", expression = "java(registration.getCheckInTime() != null)")
    RegistrationViewResponse toResponse(Registration registration);

    @Mapping(target = "eventId", source = "eventId")
    @Mapping(target = "userId", source = "userId")
    CreateRegistrationCommand toCommand(CreateRegistrationRequest request, UUID eventId, UUID userId);

}
