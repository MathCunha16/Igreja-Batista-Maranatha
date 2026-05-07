package br.com.maranatha.adapter.out.persistence.event;

import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.domain.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Component
public class EventPersistenceAdapter implements EventRepositoryPort {

    private final SpringDataEventRepository springDataEventRepository;
    private final EventMapper mapper;

    public EventPersistenceAdapter(SpringDataEventRepository springDataEventRepository, EventMapper mapper) {
        this.springDataEventRepository = springDataEventRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Event> findById(UUID id) {
        return springDataEventRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Event save(Event event) {
        EventEntity entity = mapper.toEntity(event);
        EventEntity savedEntity = springDataEventRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Page<Event> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        LocalDateTime now = LocalDateTime.now();
        Page<EventEntity> entities = springDataEventRepository.findAllOrderByUpcomingFirst(now, pageable);
        return entities.map(mapper::toDomain);
    }

    @Override
    public Optional<Event> findBySlug(String slug) {
        return springDataEventRepository.findBySlug(slug).map(mapper::toDomain);
    }

    @Override
    public Page<Event> search(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<EventEntity> pageResult = springDataEventRepository.search(query, pageable);
        return pageResult.map(mapper::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return springDataEventRepository.existsById(id);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return springDataEventRepository.existsBySlug(slug);
    }

    @Override
    public void deleteById(UUID id) {
        springDataEventRepository.deleteById(id);
    }
}
