package br.com.maranatha.adapter.in.web.notification;

import br.com.maranatha.application.port.out.notification.NotificationPort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class SseNotificationController implements SseNotificationApi {

    private final NotificationPort notificationPort;

    public SseNotificationController(NotificationPort notificationPort) {
        this.notificationPort = notificationPort;
    }

    @Override
    @GetMapping(value = "/photo-importer/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<SseEmitter> importNotifications (
            @AuthenticationPrincipal Jwt jwt

    ){
        UUID adminId = UUID.fromString(jwt.getClaimAsString("sub"));
        SseEmitter emitter = notificationPort.createSseEmitter(adminId);
        return ResponseEntity.ok(emitter);
    }
}
