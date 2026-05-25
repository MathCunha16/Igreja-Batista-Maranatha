package br.com.maranatha.application.port.in.email;

import java.util.UUID;

public interface ProcessEmailWebhookUseCase {
    void processWebhook(UUID emailLogId, String event);
}
