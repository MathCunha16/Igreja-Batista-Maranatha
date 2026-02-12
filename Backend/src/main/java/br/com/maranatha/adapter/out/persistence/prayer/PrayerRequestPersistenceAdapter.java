package br.com.maranatha.adapter.out.persistence.prayer;

import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PrayerRequestPersistenceAdapter implements PrayerRequestRepositoryPort {

    private final SpringDataPrayerRequestRepository springDataPrayerRequestRepository;
    private final PrayerRequestMapper mapper;

    public PrayerRequestPersistenceAdapter(SpringDataPrayerRequestRepository springDataPrayerRequestRepository, PrayerRequestMapper mapper) {
        this.springDataPrayerRequestRepository = springDataPrayerRequestRepository;
        this.mapper = mapper;
    }

    @Override
    public PrayerRequest save(PrayerRequest prayerRequest) {
        PrayerRequestEntity entity = mapper.toEntity(prayerRequest);
        PrayerRequestEntity savedEntity = springDataPrayerRequestRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Page<PrayerRequest> findAllPublic(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<PrayerRequestEntity> entities = springDataPrayerRequestRepository
                .findByIsPrivateFalseOrderByCreatedAtDesc(pageable);

        return entities.map(mapper::toDomain);
    }

    @Override
    public Page<PrayerRequest> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<PrayerRequestEntity> entities = springDataPrayerRequestRepository
                .findAll(pageable);

        return entities.map(mapper::toDomain);
    }

    @Override
    public Page<PrayerRequest> findAllByUserId(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return springDataPrayerRequestRepository.findByUser_IdOrderByCreatedAtDesc(userId, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<PrayerRequest> findById(UUID id) {
        return springDataPrayerRequestRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        springDataPrayerRequestRepository.deleteById(id);
    }
}