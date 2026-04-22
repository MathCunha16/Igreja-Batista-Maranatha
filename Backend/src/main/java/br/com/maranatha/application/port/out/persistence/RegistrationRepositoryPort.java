package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.Registration;
import org.springframework.data.domain.Page;

import java.util.Optional;
import java.util.UUID;

public interface RegistrationRepositoryPort {

    Registration save(Registration registration);

    Optional<Registration> findById(UUID id);

    Optional<Registration> findByUserIdAndEventId(UUID userId, UUID eventId);

    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);

    Optional<Registration> findByIdAndUserId(UUID id, UUID userId);

    boolean existsById(UUID id);

    Page<Registration> findAllByEventId(UUID eventId, int page, int size);

    Page<Registration> findAllByUserId(UUID userId, int page, int size);

    int countByTicketId(UUID ticketId);
}
