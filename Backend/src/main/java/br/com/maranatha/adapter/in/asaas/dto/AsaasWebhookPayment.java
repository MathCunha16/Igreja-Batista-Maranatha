package br.com.maranatha.adapter.in.asaas.dto;

import java.time.LocalDate;

public record AsaasWebhookPayment(
        String id,
        LocalDate paymentDate,
        String transactionReceiptUrl

) {
}
