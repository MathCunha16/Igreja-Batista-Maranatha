package br.com.maranatha.application.impl.billing;

import br.com.maranatha.application.port.in.billing.GetAllBillingsByUserUseCase;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetAllBillingByUserImpl implements GetAllBillingsByUserUseCase {

    private final BillingRepositoryPort billingRepositoryPort;

    public GetAllBillingByUserImpl(BillingRepositoryPort billingRepositoryPort) {
        this.billingRepositoryPort = billingRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Billing> execute(UUID requesterId, int page, int size) {
        return billingRepositoryPort.findAllByUserId(requesterId, page, size);
    }
}
