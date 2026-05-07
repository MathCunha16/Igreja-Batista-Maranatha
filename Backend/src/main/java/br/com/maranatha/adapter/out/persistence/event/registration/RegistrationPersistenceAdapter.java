package br.com.maranatha.adapter.out.persistence.event.registration;

import br.com.maranatha.adapter.out.persistence.event.ticket.EventTicketEntity;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Registration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class RegistrationPersistenceAdapter implements RegistrationRepositoryPort {

    private final SpringDataRegistrationRepository springDataRegistrationRepository;
    private final RegistrationMapper mapper;

    public RegistrationPersistenceAdapter(SpringDataRegistrationRepository springDataRegistrationRepository, RegistrationMapper mapper) {
        this.springDataRegistrationRepository = springDataRegistrationRepository;
        this.mapper = mapper;
    }

    @Override
    public Registration save(Registration registration) {
        RegistrationEntity entity = springDataRegistrationRepository.save(mapper.toEntity(registration));
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Registration> findById(UUID id) {
        return springDataRegistrationRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Registration> findByUserIdAndEventId(UUID userId, UUID eventId) {
        return springDataRegistrationRepository.findByUser_IdAndEvent_Id(userId, eventId)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return springDataRegistrationRepository.existsById(id);
    }

    @Override
    public boolean existsByUserIdAndEventId(UUID userId, UUID eventId) {
        return springDataRegistrationRepository.existsByUser_IdAndEvent_Id(userId, eventId);
    }

    @Override
    public boolean existsByEventId(UUID eventId) {
        return springDataRegistrationRepository.existsByEvent_Id(eventId);
    }

    @Override
    public Optional<Registration> findByIdAndUserId(UUID id, UUID userId) {
        return springDataRegistrationRepository.findByIdAndUser_Id(id, userId).map(mapper::toDomain);
    }

    @Override
    public Page<Registration> findAllByEventId(UUID eventId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RegistrationEntity> pageResult = springDataRegistrationRepository.findAllByEvent_Id(eventId, pageable);
        return pageResult.map(mapper::toDomain);
    }

    @Override
    public List<Registration> findAllByEventId(UUID eventId) {
        List<RegistrationEntity> registrationList = springDataRegistrationRepository.findAllByEvent_Id(eventId);
        return registrationList.stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Registration> saveAll(List<Registration> registrations) {
        List<RegistrationEntity> entities = registrations.stream()
                .map(mapper::toEntity)
                .toList();

        Map<UUID, EventTicketEntity> ticketById = springDataRegistrationRepository.findAllByIdIn(
                        entities.stream().map(RegistrationEntity::getId).toList()
                ).stream()
                .collect(Collectors.toMap(RegistrationEntity::getId, RegistrationEntity::getTicket));

        entities.forEach(entity -> entity.setTicket(ticketById.get(entity.getId())));

        return springDataRegistrationRepository.saveAll(entities).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Page<Registration> findAllByUserId(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<RegistrationEntity> pageResult = springDataRegistrationRepository.findAllByUser_Id(userId, pageable);
        return pageResult.map(mapper::toDomain);
    }

    @Override
    public int countByTicketId(UUID ticketId) {
        return springDataRegistrationRepository.countByTicket_Id(ticketId);
    }

}
