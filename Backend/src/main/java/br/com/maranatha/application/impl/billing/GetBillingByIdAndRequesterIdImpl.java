package br.com.maranatha.application.impl.billing;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.billing.GetBillingByIdAndRequesterIdUseCase;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.User;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetBillingByIdAndRequesterIdImpl implements GetBillingByIdAndRequesterIdUseCase {

    private final BillingRepositoryPort billingRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    public GetBillingByIdAndRequesterIdImpl(BillingRepositoryPort billingRepositoryPort, UserRepositoryPort userRepositoryPort) {
        this.billingRepositoryPort = billingRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Billing execute(UUID id, UUID requesterId) {

        User user = userRepositoryPort.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("User", requesterId));

        if(!user.isAdmin()){
            return billingRepositoryPort.findByIdAndUserId(id, requesterId)
                    .orElseThrow(() -> new ResourceNotFoundException("Billing", id));
        }

        return billingRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Billing", id));
    }
}
