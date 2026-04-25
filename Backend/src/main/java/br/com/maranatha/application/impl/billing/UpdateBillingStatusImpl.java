package br.com.maranatha.application.impl.billing;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.billing.UpdateBillingStatusCommand;
import br.com.maranatha.application.port.in.billing.UpdateBillingStatusUseCase;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Registration;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class UpdateBillingStatusImpl implements UpdateBillingStatusUseCase {

    private final BillingRepositoryPort billingRepositoryPort;
    private final RegistrationRepositoryPort registrationRepositoryPort;

    public UpdateBillingStatusImpl(BillingRepositoryPort billingRepositoryPort, RegistrationRepositoryPort registrationRepositoryPort) {
        this.billingRepositoryPort = billingRepositoryPort;
        this.registrationRepositoryPort = registrationRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(UpdateBillingStatusCommand command) {
        Billing billing = billingRepositoryPort.findByExternalTransactionId(command.externalTransactionId())
                .orElseThrow(() -> new ResourceNotFoundException("Billing", command.externalTransactionId()));

        Registration registration = registrationRepositoryPort.findById(billing.getRegistrationId())
                .orElseThrow(() -> new ResourceNotFoundException("Registration", billing.getRegistrationId()));

        billing.changeStatusTo(command.status());
        registration.changeStatusTo(command.status());

        billing.setUpdatedAt(LocalDateTime.now());
        registration.setUpdatedAt(LocalDateTime.now());

        billingRepositoryPort.save(billing);
        registrationRepositoryPort.save(registration);
    }
}
