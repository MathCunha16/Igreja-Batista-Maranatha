package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.PrayerRequest;
import org.springframework.data.domain.Page;

import java.util.Optional;
import java.util.UUID;

public interface PrayerRequestRepositoryPort {

    PrayerRequest save(PrayerRequest prayerRequest);

    Page<PrayerRequest> findAllPublic(int page, int size);

    Page<PrayerRequest> findAll(int page, int size);

    Page<PrayerRequest> findAllByUserId(UUID userId, int page, int size);

    Optional<PrayerRequest> findById(UUID id);

    void deleteById(UUID id);
}
