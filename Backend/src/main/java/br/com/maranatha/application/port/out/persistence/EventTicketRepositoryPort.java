package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.EventTicket;
import org.springframework.data.domain.Page;

import java.util.Optional;
import java.util.UUID;

public interface EventTicketRepositoryPort {

    Optional<EventTicket> findById(UUID id);

    Optional<EventTicket> findByIdAndEventId(UUID id, UUID eventId);

    Optional<EventTicket> findByIdAndEventIdForUpdate(UUID id, UUID eventId);

    EventTicket save(EventTicket eventTicket);

    Page<EventTicket> findAllByEventId(UUID eventId, int page, int size);

    boolean existsById(UUID id);

    boolean existsByIdAndEventId(UUID id, UUID eventId);

    void deactivateById(UUID id);

    void deactivateAllByEventId(UUID eventId);

    void deleteAllByEventId(UUID eventId);

}
