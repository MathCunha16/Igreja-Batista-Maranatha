package br.com.maranatha.application.impl.billing;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.billing.GetPixQrCodeUseCase;
import br.com.maranatha.application.port.out.external.billing.PixPort;
import br.com.maranatha.application.port.out.external.billing.dto.PixData;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.enums.BillingMethod;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetPixQrCodeImpl implements GetPixQrCodeUseCase {

    private final BillingRepositoryPort billingRepositoryPort;
    private final PixPort pixPort;

    public GetPixQrCodeImpl(BillingRepositoryPort billingRepositoryPort, PixPort pixPort) {
        this.billingRepositoryPort = billingRepositoryPort;
        this.pixPort = pixPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PixData execute(UUID billingId, UUID requesterId) {

        Billing billing = billingRepositoryPort.findByIdAndUserId(billingId, requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing", billingId));

        if(billing.getBillingMethod() != BillingMethod.PIX) {
            throw new BusinessRuleException("This billing is not PIX");
        }

        return pixPort.getPixBilling(billing.getExternalTransactionId());
    }
}
