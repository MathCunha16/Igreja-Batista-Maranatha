package br.com.maranatha.application.impl.event.registration;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.registration.GetAllByEventUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Registration;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetAllByEventImpl implements GetAllByEventUseCase {

    private final RegistrationRepositoryPort registrationRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;

    public GetAllByEventImpl(RegistrationRepositoryPort registrationRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        this.registrationRepositoryPort = registrationRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Registration> execute(UUID eventId, int page, int size) {

        if(!eventRepositoryPort.existsById(eventId)){
            throw new ResourceNotFoundException("Event", eventId);
        }

        return registrationRepositoryPort.findAllByEventId(eventId, page, size);
    }
}
