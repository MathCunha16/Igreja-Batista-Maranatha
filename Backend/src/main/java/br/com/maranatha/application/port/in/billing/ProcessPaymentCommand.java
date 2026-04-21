package br.com.maranatha.application.port.in.billing;

import br.com.maranatha.domain.model.enums.BillingStatus;

import java.time.LocalDateTime;

public record ProcessPaymentCommand(
        String externalTransactionId,
        BillingStatus status,
        String paymentReceiptUrl,
        LocalDateTime paidAt
) {
}
