package br.com.maranatha.application.port.in.event.registration;

import br.com.maranatha.domain.model.enums.PaymentStatus;

import java.util.UUID;

public record UpdateRegistrationStatusCommand(
        UUID registrationId,
        PaymentStatus newStatus
) {
}
