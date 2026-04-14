package br.com.maranatha.application.port.in.event.registration;

import br.com.maranatha.domain.model.Registration;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface GetAllByEventUseCase {
    Page<Registration> execute(UUID eventId, int page, int size);
}
