package br.com.maranatha.application.impl.billing;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.billing.ProcessPaymentCommand;
import br.com.maranatha.application.port.in.billing.ConfirmPaymentUseCase;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.Registration;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class ConfirmPaymentImpl implements ConfirmPaymentUseCase {

    private final BillingRepositoryPort billingRepositoryPort;
    private final RegistrationRepositoryPort registrationRepositoryPort;

    public ConfirmPaymentImpl(BillingRepositoryPort billingRepositoryPort, RegistrationRepositoryPort registrationRepositoryPort) {
        this.billingRepositoryPort = billingRepositoryPort;
        this.registrationRepositoryPort = registrationRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(ProcessPaymentCommand command) {

        if(command.status() != BillingStatus.PAID) {
            throw new BusinessRuleException("This billing is not paid");
        }

        Billing billing = billingRepositoryPort.findByExternalTransactionId(command.externalTransactionId())
                .orElseThrow(() -> new ResourceNotFoundException("Billing", command.externalTransactionId()));

        if (billing.getStatus() == BillingStatus.PAID) {
            throw new BusinessRuleException("This billing is already paid");
        }

        billing.setStatus(BillingStatus.PAID);
        billing.setPaidAt(command.paidAt());
        billing.setPaymentReceiptUrl(command.paymentReceiptUrl());
        billing.setUpdatedAt(LocalDateTime.now());

        Registration registration = registrationRepositoryPort.findById(billing.getRegistrationId())
                .orElseThrow(() -> new ResourceNotFoundException("Registration", billing.getRegistrationId()));

        registration.setStatus(BillingStatus.PAID);
        registration.setUpdatedAt(LocalDateTime.now());
        registrationRepositoryPort.save(registration);
        billingRepositoryPort.save(billing);
    }
}
