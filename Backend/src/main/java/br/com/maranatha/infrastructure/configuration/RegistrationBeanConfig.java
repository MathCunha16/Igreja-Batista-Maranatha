package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.event.registration.*;
import br.com.maranatha.application.port.in.event.registration.*;
import br.com.maranatha.application.port.out.external.billing.BillingPort;
import br.com.maranatha.application.port.out.external.billing.CustomerPort;
import br.com.maranatha.application.port.out.persistence.*;
import br.com.maranatha.application.utils.CryptoUtil;
import br.com.maranatha.application.utils.QRCodeGeneratorUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RegistrationBeanConfig {

    @Bean
    public CreateRegistrationUseCase createRegistrationUseCase(RegistrationRepositoryPort registrationRepositoryPort, EventRepositoryPort eventRepositoryPort, EventTicketRepositoryPort eventTicketRepositoryPort, UserRepositoryPort userRepositoryPort, BillingRepositoryPort billingRepositoryPort, CustomerPort customerPort, BillingPort billingPort) {
        return new CreateRegistrationImpl(
                registrationRepositoryPort,
                eventTicketRepositoryPort,
                eventRepositoryPort,
                userRepositoryPort,
                billingRepositoryPort,
                customerPort,
                billingPort
        );
    }

    @Bean
    public GetAllByUserUseCase getAllUserRegistrationsUseCase(RegistrationRepositoryPort registrationRepositoryPort, UserRepositoryPort userRepositoryPort) {
        return new GetAllByUserImpl(
                registrationRepositoryPort,
                userRepositoryPort
        );
    }

    @Bean
    public GetAllByEventUseCase getAllByEventUseCase(RegistrationRepositoryPort registrationRepositoryPort, EventRepositoryPort eventRepositoryPort) {
        return new GetAllByEventImpl(
                registrationRepositoryPort,
                eventRepositoryPort
        );
    }

    @Bean
    public GetRegistrationByIdUseCase getRegistrationByIdUseCase(RegistrationRepositoryPort registrationRepositoryPort) {
        return new GetRegistrationByIdImpl(registrationRepositoryPort);
    }

    @Bean
    public UpdateRegistrationStatusUseCase updateRegistrationStatusUseCase(RegistrationRepositoryPort registrationRepositoryPort, EventTicketRepositoryPort eventTicketRepositoryPort) {
        return new UpdateRegistrationStatusImpl(
                registrationRepositoryPort,
                eventTicketRepositoryPort
        );
    }

    @Bean
    public GenerateRegistrationQRCodeUseCase generateRegistrationQRCodeUseCase(RegistrationRepositoryPort registrationRepositoryPort, QRCodeGeneratorUtil qrCodeGeneratorUtil, CryptoUtil cryptoUtil) {
        return new GenerateRegistrationQRCodeImpl(
                registrationRepositoryPort,
                qrCodeGeneratorUtil,
                cryptoUtil
        );
    }

    @Bean
    public CheckInRegistrationUseCase checkInRegistrationUseCase(RegistrationRepositoryPort registrationRepositoryPort, CryptoUtil cryptoUtil) {
        return new CheckInRegistrationImpl(
                registrationRepositoryPort,
                cryptoUtil
        );
    }

    @Bean
    public CancelRegistrationUseCase cancelRegistrationUseCase(RegistrationRepositoryPort registrationRepositoryPort, BillingRepositoryPort billingRepositoryPort, EventRepositoryPort eventRepositoryPort, EventTicketRepositoryPort eventTicketRepositoryPort, BillingPort billingPort, ApplicationEventPublisher applicationEventPublisher) {
        return new CancelRegistrationImpl(
                registrationRepositoryPort,
                billingRepositoryPort,
                eventRepositoryPort,
                eventTicketRepositoryPort,
                billingPort,
                applicationEventPublisher
        );
    }
}
