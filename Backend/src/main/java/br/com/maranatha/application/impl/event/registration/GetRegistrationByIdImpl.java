package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.GetRegistrationByIdUseCase;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Registration;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetRegistrationByIdImpl implements GetRegistrationByIdUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;

    public GetRegistrationByIdImpl(RegistrationRepositoryPort registrationRepositoryPort) {
        this.registrationRepositoryPort = registrationRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Registration execute(UUID id) {
        return registrationRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration", id));
    }
}
