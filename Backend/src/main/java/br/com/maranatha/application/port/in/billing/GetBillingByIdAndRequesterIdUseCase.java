package br.com.maranatha.application.port.in.billing;

import br.com.maranatha.domain.model.Billing;

import java.util.UUID;

public interface GetBillingByIdAndRequesterIdUseCase {
    Billing execute(UUID id, UUID requesterId);
}
