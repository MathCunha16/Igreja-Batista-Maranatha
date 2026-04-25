package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.GetAllByUserUseCase;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.Registration;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetAllByUserImpl implements GetAllByUserUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    public GetAllByUserImpl(RegistrationRepositoryPort registrationRepositoryPort, UserRepositoryPort userRepositoryPort) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Registration> execute(UUID userId, int page, int size) {

        if(!userRepositoryPort.existsById(userId)){
            throw new ResourceNotFoundException("User", userId);
        }

        return registrationRepositoryPort.findAllByUserId(userId, page, size);
    }
}
