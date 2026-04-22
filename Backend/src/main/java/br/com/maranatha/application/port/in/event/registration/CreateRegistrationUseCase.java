package br.com.maranatha.application.port.in.event.registration;

public interface CreateRegistrationUseCase {
    CreateRegistrationOutput execute(CreateRegistrationCommand command);
}
