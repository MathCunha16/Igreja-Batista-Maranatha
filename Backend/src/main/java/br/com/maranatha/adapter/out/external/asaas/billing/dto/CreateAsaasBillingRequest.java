package br.com.maranatha.adapter.out.external.asaas.billing.dto;

import br.com.maranatha.domain.model.enums.BillingMethod;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateAsaasBillingRequest(
        @JsonProperty("customer")
        @NotBlank(message = "Customer id is required")
        String asaasCustomerId,

        @JsonProperty("billingType")
        @NotNull(message = "Billing method is required")
        BillingMethod billingMethod,

        @NotNull(message = "Value is required")
        BigDecimal value,

        @NotNull(message = "Due date is required")
        LocalDate dueDate

) {
}
