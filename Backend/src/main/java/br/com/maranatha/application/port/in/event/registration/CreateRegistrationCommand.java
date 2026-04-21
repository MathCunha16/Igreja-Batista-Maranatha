package br.com.maranatha.application.port.in.event.registration;

import br.com.maranatha.domain.model.enums.BillingMethod;

import java.util.UUID;

public record CreateRegistrationCommand(
        UUID eventId,
        UUID ticketId,
        UUID userId,
        String accessCode,
        String cpf,
        String phone,
        BillingMethod billingMethod
) {
}
