package br.com.maranatha.application.port.out.notification;

import br.com.maranatha.application.port.out.notification.dto.NotificationEvent;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

public interface NotificationPort {
    void sendNotification(UUID userId, NotificationEvent notificationEvent);
    SseEmitter createSseEmitter(UUID userId);
}
