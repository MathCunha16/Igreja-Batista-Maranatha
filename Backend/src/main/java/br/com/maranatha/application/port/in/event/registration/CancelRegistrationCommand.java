package br.com.maranatha.application.port.in.event.registration;

import java.util.UUID;

public record CancelRegistrationCommand(
        UUID requesterId,
        UUID registrationId,
        boolean isAdmin
) {
}
