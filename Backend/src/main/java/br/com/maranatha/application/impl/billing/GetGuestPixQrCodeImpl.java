package br.com.maranatha.application.impl.billing;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ForbiddenAccessException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.billing.GetGuestPixQrCodeUseCase;
import br.com.maranatha.application.port.out.external.billing.PixPort;
import br.com.maranatha.application.port.out.external.billing.dto.PixData;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.enums.BillingMethod;
import br.com.maranatha.domain.model.enums.BillingStatus;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

public class GetGuestPixQrCodeImpl implements GetGuestPixQrCodeUseCase {

    private final BillingRepositoryPort billingRepositoryPort;
    private final PixPort pixPort;

    public GetGuestPixQrCodeImpl(BillingRepositoryPort billingRepositoryPort, PixPort pixPort) {
        this.billingRepositoryPort = billingRepositoryPort;
        this.pixPort = pixPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PixData execute(UUID billingId) {
        Billing billing = billingRepositoryPort.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing", billingId));

        if (billing.getStatus() != BillingStatus.PENDING) {
            throw new ForbiddenAccessException("This link is no longer active because the billing is already processed.");
        }

        if (billing.getDueDate().isBefore(LocalDate.now())) {
            throw new ForbiddenAccessException("This payment link is expired due to unpaid status.");
        }

        if (billing.getBillingMethod() != BillingMethod.PIX) {
            throw new BusinessRuleException("This billing is not PIX");
        }

        return pixPort.getPixBilling(billing.getExternalTransactionId());
    }
}
