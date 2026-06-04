package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.billing.*;
import br.com.maranatha.application.port.in.billing.*;
import br.com.maranatha.application.port.out.external.billing.BillingPort;
import br.com.maranatha.application.port.out.external.billing.PixPort;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BillingBeanConfig {

    @Bean
    public GetBillingByIdAndRequesterIdUseCase getBillingByIdAndRequesterIdUseCase(
            BillingRepositoryPort billingRepositoryPort,
            UserRepositoryPort userRepositoryPort
    ) {
        return new GetBillingByIdAndRequesterIdImpl(billingRepositoryPort, userRepositoryPort);
    }

    @Bean
    public GetPixQrCodeUseCase getPixQrCodeUseCase(BillingRepositoryPort billingRepositoryPort, PixPort pixPort) {
        return new GetPixQrCodeImpl(billingRepositoryPort, pixPort);
    }

    @Bean
    public ConfirmPaymentUseCase confirmPaymentUseCase(BillingRepositoryPort billingRepositoryPort, RegistrationRepositoryPort registrationRepositoryPort) {
        return new ConfirmPaymentImpl(billingRepositoryPort, registrationRepositoryPort);
    }

    @Bean
    public UpdateBillingStatusUseCase updateBillingStatusUseCase(BillingRepositoryPort billingRepositoryPort, RegistrationRepositoryPort registrationRepositoryPort) {
        return new UpdateBillingStatusImpl(billingRepositoryPort, registrationRepositoryPort);
    }

    @Bean
    public GetAllBillingsByUserUseCase getAllBillingsByUserUseCase(BillingRepositoryPort billingRepositoryPort) {
        return new GetAllBillingByUserImpl(billingRepositoryPort);
    }

    @Bean
    public DeleteBillingByIdUseCase deleteBillingByIdUseCase(BillingRepositoryPort billingRepositoryPort, BillingPort billingPort) {
        return new DeleteBillingByIdImpl(billingRepositoryPort, billingPort);
    }

    @Bean
    public GetGuestBillingByIdUseCase getGuestBillingByIdUseCase(BillingRepositoryPort billingRepositoryPort) {
        return new GetGuestBillingByIdImpl(billingRepositoryPort);
    }

    @Bean
    public GetGuestPixQrCodeUseCase getGuestPixQrCodeUseCase(BillingRepositoryPort billingRepositoryPort, PixPort pixPort){
        return new GetGuestPixQrCodeImpl(billingRepositoryPort, pixPort);
    }
}
