package br.com.maranatha.application.port.in.event.registration;

import br.com.maranatha.domain.model.Registration;

import java.util.UUID;

public interface GetRegistrationByIdUseCase {
    Registration execute(UUID id);
}
