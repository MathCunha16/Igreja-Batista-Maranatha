package br.com.maranatha.application.port.in.event.registration;

import br.com.maranatha.domain.model.Registration;

public interface CancelRegistrationUseCase {
    Registration execute(CancelRegistrationCommand command);
}
