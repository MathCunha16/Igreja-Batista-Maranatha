package br.com.maranatha.adapter.in.web.billing.dto;

import br.com.maranatha.domain.model.enums.BillingMethod;
import br.com.maranatha.domain.model.enums.BillingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record BillingViewResponse(
        UUID id,
        UUID registrationId,
        BillingMethod billingMethod,
        BigDecimal amount,
        BillingStatus status,
        LocalDate dueDate,
        LocalDateTime paidAt,
        LocalDateTime createdAt
) {
}
