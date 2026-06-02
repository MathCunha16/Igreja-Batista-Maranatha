package br.com.maranatha.adapter.in.web.notification;

import br.com.maranatha.application.port.out.notification.NotificationPort;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Integration Tests for SseNotificationController")
class SseNotificationControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationPort notificationPort;

    @Test
    @DisplayName("Should subscribe to photo importer notifications successfully (Admin Only)")
    void shouldSubscribeToNotificationsSuccessfully() throws Exception {
        UUID adminId = UUID.randomUUID();
        SseEmitter emitter = new SseEmitter();
        when(notificationPort.createSseEmitter(any(UUID.class))).thenReturn(emitter);

        mockMvc.perform(get("/api/v1/notifications/photo-importer/subscribe")
                        .with(jwt().jwt(builder -> builder
                                .subject(adminId.toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(request().asyncStarted());

        verify(notificationPort).createSseEmitter(adminId);
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to subscribe")
    void shouldReturnForbiddenForNonAdminSubscription() throws Exception {
        UUID memberId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/notifications/photo-importer/subscribe")
                        .with(jwt().jwt(builder -> builder
                                .subject(memberId.toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when subscribing without a token")
    void shouldReturnUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/notifications/photo-importer/subscribe"))
                .andExpect(status().isUnauthorized());
    }
}
