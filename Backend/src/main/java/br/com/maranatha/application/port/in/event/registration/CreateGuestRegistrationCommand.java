package br.com.maranatha.application.port.in.event.registration;

import br.com.maranatha.domain.model.enums.BillingMethod;

import java.util.UUID;

public record CreateGuestRegistrationCommand(
        UUID eventId,
        UUID ticketId,
        String fullName,
        String email,
        String password,
        String cpf,
        String phone,
        String accessCode,
        BillingMethod billingMethod
) {
}
