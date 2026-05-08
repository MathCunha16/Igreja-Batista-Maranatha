package br.com.maranatha.application.port.in.event.registration;

import br.com.maranatha.domain.model.Registration;

import java.util.UUID;

public record RegistrationWithUserDetails(
        Registration registration,
        String fullName,
        String profileImageUrl,
        UUID billingId
) {
}
