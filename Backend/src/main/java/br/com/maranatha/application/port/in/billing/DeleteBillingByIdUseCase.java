package br.com.maranatha.application.port.in.billing;

import java.util.UUID;

public interface DeleteBillingByIdUseCase {
    void execute(UUID billingId);
}
