package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.PrayerRequest;

public interface PrayerRequestRepositoryPort {

    void save(PrayerRequest prayerRequest);
}
