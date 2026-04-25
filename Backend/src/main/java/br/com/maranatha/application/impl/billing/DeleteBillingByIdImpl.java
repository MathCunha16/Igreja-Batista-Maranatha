package br.com.maranatha.application.impl.billing;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.billing.DeleteBillingByIdUseCase;
import br.com.maranatha.application.port.out.external.billing.BillingPort;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteBillingByIdImpl implements DeleteBillingByIdUseCase {

    private final BillingRepositoryPort billingRepositoryPort;
    private final BillingPort billingPort;

    public DeleteBillingByIdImpl(BillingRepositoryPort billingRepositoryPort, BillingPort billingPort) {
        this.billingRepositoryPort = billingRepositoryPort;
        this.billingPort = billingPort;
    }

    @Override
    @Transactional
    public void execute(UUID billingId) {

        Billing billing = billingRepositoryPort.findById(billingId)
                        .orElseThrow(() -> new ResourceNotFoundException("Billing", billingId));

        BillingStatus status = billing.getStatus();

        if (status.equals(BillingStatus.PENDING) || status.equals(BillingStatus.FAILED)){
            billingPort.deleteBilling(billing.getExternalTransactionId());
        } else {
            throw new BusinessRuleException("This billing cannot be deleted");
        }
    }
}
