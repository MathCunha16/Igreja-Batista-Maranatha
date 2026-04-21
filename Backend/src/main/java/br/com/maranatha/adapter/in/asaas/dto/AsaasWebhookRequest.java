package br.com.maranatha.adapter.in.asaas.dto;

public record AsaasWebhookRequest(
        String event,
        AsaasWebhookPayment payment
) {
}
