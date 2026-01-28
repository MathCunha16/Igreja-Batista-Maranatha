package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.prayer.CreatePrayerRequestImpl;
import br.com.maranatha.application.impl.prayer.ListAllRequestsImpl;
import br.com.maranatha.application.impl.prayer.ListPublicRequestsImpl;
import br.com.maranatha.application.impl.prayer.ListUserRequestsImpl;
import br.com.maranatha.application.port.in.prayer.CreatePrayerRequestUseCase;
import br.com.maranatha.application.port.in.prayer.ListAllRequestsUseCase;
import br.com.maranatha.application.port.in.prayer.ListPublicRequestsUseCase;
import br.com.maranatha.application.port.in.prayer.ListUserRequestsUseCase;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PrayerRequestConfig {

    @Bean
    public CreatePrayerRequestUseCase createPrayerRequestUseCase
            (PrayerRequestRepositoryPort prayerRequestRepositoryPort) {
        return new CreatePrayerRequestImpl(prayerRequestRepositoryPort);
    }

    @Bean
    public ListPublicRequestsUseCase listPublicRequestsUseCase
            (PrayerRequestRepositoryPort prayerRequestRepositoryPort) {
        return new ListPublicRequestsImpl(prayerRequestRepositoryPort);
    }

    @Bean
    public ListAllRequestsUseCase listAllRequestsUseCase(
            PrayerRequestRepositoryPort prayerRequestRepositoryPort) {
        return new ListAllRequestsImpl(prayerRequestRepositoryPort);
    }

    @Bean
    public ListUserRequestsUseCase listUserRequestsUseCase(
            PrayerRequestRepositoryPort prayerRequestRepositoryPort) {
        return new ListUserRequestsImpl(prayerRequestRepositoryPort);
    }
}