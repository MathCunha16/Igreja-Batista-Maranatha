package br.com.maranatha.application.impl.billing;

import br.com.maranatha.application.exception.ForbiddenAccessException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.billing.GetGuestBillingByIdUseCase;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

public class GetGuestBillingByIdImpl implements GetGuestBillingByIdUseCase {

    private final BillingRepositoryPort billingRepositoryPort;

    public GetGuestBillingByIdImpl(BillingRepositoryPort billingRepositoryPort) {
        this.billingRepositoryPort = billingRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Billing execute(UUID billingId) {
        Billing billing = billingRepositoryPort.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing", billingId));

        if (billing.getStatus() != BillingStatus.PENDING && billing.getStatus() != BillingStatus.PAID) {
            throw new ForbiddenAccessException("This link is no longer active because the billing is already processed.");
        }

        if (billing.getStatus() == BillingStatus.PENDING && billing.getDueDate().isBefore(LocalDate.now())) {
            throw new ForbiddenAccessException("This payment link is expired due to unpaid status.");
        }

        return billing;
    }
}
