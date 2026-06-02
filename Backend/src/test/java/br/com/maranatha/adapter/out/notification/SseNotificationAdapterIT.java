package br.com.maranatha.adapter.out.notification;

import br.com.maranatha.application.port.out.notification.dto.NotificationEvent;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Integration Tests for SseNotificationAdapter")
class SseNotificationAdapterIT extends BaseIntegrationTest {

    @Autowired
    private SseNotificationAdapter sseNotificationAdapter;

    @SuppressWarnings("unchecked")
    private Map<UUID, SseEmitter> getEmittersMap() throws Exception {
        Field field = SseNotificationAdapter.class.getDeclaredField("emitters");
        field.setAccessible(true);
        return (Map<UUID, SseEmitter>) field.get(sseNotificationAdapter);
    }

    private Runnable getCompletionCallback(SseEmitter emitter) throws Exception {
        Field field = ResponseBodyEmitter.class.getDeclaredField("completionCallback");
        field.setAccessible(true);
        return (Runnable) field.get(emitter);
    }

    private Runnable getTimeoutCallback(SseEmitter emitter) throws Exception {
        Field field = ResponseBodyEmitter.class.getDeclaredField("timeoutCallback");
        field.setAccessible(true);
        return (Runnable) field.get(emitter);
    }

    @SuppressWarnings("unchecked")
    private Consumer<Throwable> getErrorCallback(SseEmitter emitter) throws Exception {
        Field field = ResponseBodyEmitter.class.getDeclaredField("errorCallback");
        field.setAccessible(true);
        return (Consumer<Throwable>) field.get(emitter);
    }

    @BeforeEach
    void setUp() throws Exception {
        getEmittersMap().clear();
    }

    @Test
    @DisplayName("Should create SSE emitter successfully and store it in the registry map")
    void shouldCreateSseEmitterSuccessfully() throws Exception {
        UUID userId = UUID.randomUUID();
        SseEmitter emitter = sseNotificationAdapter.createSseEmitter(userId);

        assertNotNull(emitter);
        assertEquals(600000L, emitter.getTimeout());

        Map<UUID, SseEmitter> emitters = getEmittersMap();
        assertTrue(emitters.containsKey(userId));
        assertSame(emitter, emitters.get(userId));
    }

    @Test
    @DisplayName("Should complete existing emitter when creating a new emitter for the same user")
    void shouldCompleteExistingEmitterWhenCreatingNewEmitter() throws Exception {
        UUID userId = UUID.randomUUID();
        
        // Mock existing emitter
        SseEmitter mockExistingEmitter = mock(SseEmitter.class);
        getEmittersMap().put(userId, mockExistingEmitter);

        // Call createSseEmitter (which should complete the existing one)
        SseEmitter newEmitter = sseNotificationAdapter.createSseEmitter(userId);

        // Verify existing emitter was completed
        verify(mockExistingEmitter).complete();

        // Verify map now has the new emitter
        Map<UUID, SseEmitter> emitters = getEmittersMap();
        assertTrue(emitters.containsKey(userId));
        assertSame(newEmitter, emitters.get(userId));
    }

    @Test
    @DisplayName("Should invoke callbacks to clean up emitters map on completion, timeout, and error")
    void shouldCleanUpEmittersMapOnCallbacks() throws Exception {
        UUID userId = UUID.randomUUID();
        SseEmitter emitter = sseNotificationAdapter.createSseEmitter(userId);

        Map<UUID, SseEmitter> emitters = getEmittersMap();
        assertTrue(emitters.containsKey(userId));

        // Test Completion Callback
        Runnable completionCallback = getCompletionCallback(emitter);
        assertNotNull(completionCallback);
        completionCallback.run();
        assertFalse(emitters.containsKey(userId));

        // Re-create and test Timeout Callback
        SseEmitter emitter2 = sseNotificationAdapter.createSseEmitter(userId);
        assertTrue(emitters.containsKey(userId));
        Runnable timeoutCallback = getTimeoutCallback(emitter2);
        assertNotNull(timeoutCallback);
        timeoutCallback.run();
        assertFalse(emitters.containsKey(userId));

        // Re-create and test Error Callback
        SseEmitter emitter3 = sseNotificationAdapter.createSseEmitter(userId);
        assertTrue(emitters.containsKey(userId));
        Consumer<Throwable> errorCallback = getErrorCallback(emitter3);
        assertNotNull(errorCallback);
        errorCallback.accept(new RuntimeException("Connection error"));
        assertFalse(emitters.containsKey(userId));
    }

    @Test
    @DisplayName("Should not remove new emitter when old emitter callback is fired")
    void shouldNotRemoveNewEmitterWhenOldEmitterCallbackFires() throws Exception {
        UUID userId = UUID.randomUUID();
        
        // Create first emitter (old) and get its callback
        SseEmitter oldEmitter = sseNotificationAdapter.createSseEmitter(userId);
        Runnable oldCompletionCallback = getCompletionCallback(oldEmitter);
        assertNotNull(oldCompletionCallback);

        // Create second emitter (new) which replaces the old one
        SseEmitter newEmitter = sseNotificationAdapter.createSseEmitter(userId);
        
        Map<UUID, SseEmitter> emitters = getEmittersMap();
        assertTrue(emitters.containsKey(userId));
        assertSame(newEmitter, emitters.get(userId));

        // Trigger old emitter's completion callback
        oldCompletionCallback.run();

        // The map should still contain the new emitter
        assertTrue(emitters.containsKey(userId));
        assertSame(newEmitter, emitters.get(userId));
    }

    @Test
    @DisplayName("Should handle sendNotification successfully when emitter exists")
    void shouldSendNotificationSuccessfully() {
        UUID userId = UUID.randomUUID();
        sseNotificationAdapter.createSseEmitter(userId);

        NotificationEvent event = new NotificationEvent(
                "IMPORT_STATUS",
                "SUCCESS",
                UUID.randomUUID(),
                "Import completed"
        );

        // Verify it runs without exception
        assertDoesNotThrow(() -> sseNotificationAdapter.sendNotification(userId, event));
    }

    @Test
    @DisplayName("Should handle sendNotification gracefully when emitter does not exist")
    void shouldHandleSendNotificationWhenEmitterDoesNotExist() {
        UUID userId = UUID.randomUUID();
        NotificationEvent event = new NotificationEvent(
                "IMPORT_STATUS",
                "SUCCESS",
                UUID.randomUUID(),
                "Import completed"
        );

        assertDoesNotThrow(() -> sseNotificationAdapter.sendNotification(userId, event));
    }

    @Test
    @DisplayName("Should handle IOException in sendNotification by completing with error and removing emitter")
    void shouldHandleIOExceptionOnSend() throws Exception {
        UUID userId = UUID.randomUUID();
        
        // Mock SseEmitter to throw IOException on send
        SseEmitter mockEmitter = mock(SseEmitter.class);
        doThrow(new IOException("Simulated write error")).when(mockEmitter).send(any(SseEmitter.SseEventBuilder.class));

        // Put the mock emitter into the adapter's emitters map
        getEmittersMap().put(userId, mockEmitter);

        NotificationEvent event = new NotificationEvent(
                "IMPORT_STATUS",
                "SUCCESS",
                UUID.randomUUID(),
                "Import completed"
        );

        // Run sendNotification, which should catch IOException, completeWithError and remove it from map
        assertDoesNotThrow(() -> sseNotificationAdapter.sendNotification(userId, event));

        verify(mockEmitter).completeWithError(any(IOException.class));
        assertFalse(getEmittersMap().containsKey(userId));
    }
}
