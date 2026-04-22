package br.com.maranatha.adapter.out.external.asaas.billing.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record AsaasBillingResponse(
        @JsonProperty("id") @NotBlank(message = "Transaction Is required")
        String externalTransactionId
) {
}
