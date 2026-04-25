package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.Event;
import org.springframework.data.domain.Page;

import java.util.Optional;
import java.util.UUID;

public interface EventRepositoryPort {

    Optional<Event> findById(UUID id);

    Optional<Event> findBySlug(String slug);

    Event save(Event event);

    Page<Event> findAll(int page, int size);

    Page<Event> search(String query, int page, int size);

    boolean existsById(UUID id);

    boolean existsBySlug(String slug);

    void deleteById(UUID id);

}
