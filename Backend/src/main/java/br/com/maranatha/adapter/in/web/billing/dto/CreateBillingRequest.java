package br.com.maranatha.adapter.in.web.billing.dto;

import br.com.maranatha.domain.model.enums.BillingMethod;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateBillingRequest(
        @NotNull(message = "Registration ID is required")
        UUID registrationId,
        @NotNull(message = "Billing method is required")
        BillingMethod billingMethod
) {
}
