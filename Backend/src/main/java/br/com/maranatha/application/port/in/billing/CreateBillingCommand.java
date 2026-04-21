package br.com.maranatha.application.port.in.billing;

import br.com.maranatha.domain.model.enums.BillingMethod;

import java.util.UUID;

public record CreateBillingCommand(
        UUID registrationId,
        UUID requesterId,
        BillingMethod billingMethod
) {
}
