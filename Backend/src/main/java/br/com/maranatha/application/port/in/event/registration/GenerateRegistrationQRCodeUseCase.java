package br.com.maranatha.application.port.in.event.registration;

import java.util.UUID;

public interface GenerateRegistrationQRCodeUseCase {
    byte[] execute(UUID registrationId, UUID requesterUserId);
}
