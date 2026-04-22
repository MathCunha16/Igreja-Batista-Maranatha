package br.com.maranatha.application.port.in.billing;

import br.com.maranatha.domain.model.enums.BillingStatus;

public record UpdateBillingStatusCommand(
        String externalTransactionId,
        BillingStatus status
) {
}
