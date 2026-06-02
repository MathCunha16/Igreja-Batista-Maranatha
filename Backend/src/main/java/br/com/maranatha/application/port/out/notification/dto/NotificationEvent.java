package br.com.maranatha.application.port.out.notification.dto;

import java.util.UUID;

public record NotificationEvent(
        String type,
        String status,
        UUID albumId,
        String message
) {
}
