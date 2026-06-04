package br.com.maranatha.application.port.in.event.registration;

public interface CreateGuestRegistrationUseCase {
    CreateRegistrationOutput execute(CreateGuestRegistrationCommand command);
}
