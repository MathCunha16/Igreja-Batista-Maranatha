package br.com.maranatha.adapter.out.notification;

import br.com.maranatha.application.port.out.notification.NotificationPort;
import br.com.maranatha.application.port.out.notification.dto.NotificationEvent;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SseNotificationAdapter implements NotificationPort {

    private final Map<UUID, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final Logger logger = org.slf4j.LoggerFactory.getLogger(SseNotificationAdapter.class);

    private static final long TIMEOUT = 600000L; // 10 minutes

    @Override
    public SseEmitter createSseEmitter(UUID userId) {
        SseEmitter existingEmitter = emitters.get(userId);
        if (existingEmitter != null) {
            existingEmitter.complete();
            emitters.remove(userId);
        }

        SseEmitter emitter = new SseEmitter(TIMEOUT);

        try {
            emitter.send(SseEmitter.event().name("connect").data("connected"));
        } catch (IOException e) {
            return emitter;
        }

        emitter.onCompletion(() -> emitters.remove(userId, emitter));
        emitter.onTimeout(() -> emitters.remove(userId, emitter));
        emitter.onError(t -> emitters.remove(userId, emitter));

        emitters.put(userId, emitter);

        return emitter;
    }

    @Override
    public void sendNotification(UUID userId, NotificationEvent notificationEvent) {
        SseEmitter emitter = emitters.get(userId);

        if (emitter != null) {
            try {
                emitter.send(
                        SseEmitter.event()
                                .name(notificationEvent.type())
                                .data(notificationEvent)
                );

            } catch (Exception e) {
                logger.warn("Fail trying to send SSE notification to User: {}: {}", userId, e.getMessage());
                try {
                    emitter.completeWithError(e);
                } catch (Exception ex) {
                    // Ignores an exception for a broken channel
                }
                emitters.remove(userId);
            }
        } else {
            logger.warn("User {} not found in the emitters map", userId);
        }
    }

}