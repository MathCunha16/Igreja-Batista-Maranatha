package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.prayer.*;
import br.com.maranatha.application.port.in.prayer.*;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PrayerRequestBeanConfig {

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

    @Bean
    public DeletePrayerUseCase deletePrayerUseCase(PrayerRequestRepositoryPort prayerRequestRepositoryPort) {
        return new DeletePrayerRequestImpl(prayerRequestRepositoryPort);
    }

    @Bean
    public UpdatePrayerStatusUseCase updatePrayerRequestUseCase(PrayerRequestRepositoryPort prayerRequestRepositoryPort) {
        return new UpdatePrayerStatusImpl(prayerRequestRepositoryPort);
    }
}