package br.com.maranatha.adapter.out.persistence.prayer;

import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.domain.model.PrayerRequest;
import org.springframework.stereotype.Component;

@Component
public class PrayerRequestPersistenceAdapter implements PrayerRequestRepositoryPort {

    private final SpringDataPrayerRequestRepository springDataPrayerRequestRepository;
    private final PrayerRequestMapper mapper;

    public PrayerRequestPersistenceAdapter(SpringDataPrayerRequestRepository springDataPrayerRequestRepository, PrayerRequestMapper mapper) {
        this.springDataPrayerRequestRepository = springDataPrayerRequestRepository;
        this.mapper = mapper;
    }

    @Override
    public void save(PrayerRequest prayerRequest) {
        PrayerRequestEntity entity = mapper.toEntity(prayerRequest);
        springDataPrayerRequestRepository.save(entity);
    }

}
