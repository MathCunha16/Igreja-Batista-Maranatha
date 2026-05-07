package br.com.maranatha.adapter.out.persistence.event.ticket;

import br.com.maranatha.application.port.out.persistence.EventTicketRepositoryPort;
import br.com.maranatha.domain.model.EventTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class EventTicketPersistenceAdapter implements EventTicketRepositoryPort {

    private final SpringDataEventTicketRepository springDataEventTicketRepository;
    private final EventTicketMapper mapper;

    public EventTicketPersistenceAdapter(SpringDataEventTicketRepository springDataEventTicketRepository, EventTicketMapper mapper) {
        this.springDataEventTicketRepository = springDataEventTicketRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<EventTicket> findById(UUID id) {
        return springDataEventTicketRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<EventTicket> findByIdAndEventId(UUID id, UUID eventId) {
        return springDataEventTicketRepository.findByIdAndEvent_Id(id, eventId).map(mapper::toDomain);
    }

    @Override
    public Optional<EventTicket> findByIdAndEventIdForUpdate(UUID id, UUID eventId) {
        return springDataEventTicketRepository.findByIdAndEventIdForUpdate(id, eventId).map(mapper::toDomain);
    }

    @Override
    public EventTicket save(EventTicket eventTicket) {
        EventTicketEntity entity = springDataEventTicketRepository.save(mapper.toEntity(eventTicket));
        return mapper.toDomain(entity);
    }

    @Override
    public Page<EventTicket> findAllByEventId(UUID eventId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size).withSort(Sort.by("createdAt").descending());
        Page<EventTicketEntity> entities = springDataEventTicketRepository.findAllByEvent_Id(eventId, pageable);
        return entities.map(mapper::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return springDataEventTicketRepository.existsById(id);
    }

    @Override
    public boolean existsByIdAndEventId(UUID id, UUID eventId) {
        return springDataEventTicketRepository.existsByIdAndEvent_Id(id, eventId);
    }

    @Override
    public void deactivateById(UUID id) {
        springDataEventTicketRepository.softDelete(id);
    }

    @Override
    public void deactivateAllByEventId(UUID eventId) {
        springDataEventTicketRepository.softDeleteAllByEventId(eventId);
    }

    @Override
    public void deleteAllByEventId(UUID eventId) {
        springDataEventTicketRepository.deleteAllByEvent_Id(eventId);
    }
}
