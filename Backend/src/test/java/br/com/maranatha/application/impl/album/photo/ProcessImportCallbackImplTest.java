package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.port.in.album.photo.ProcessImportCallbackCommand;
import br.com.maranatha.application.port.out.notification.NotificationPort;
import br.com.maranatha.application.port.out.notification.dto.NotificationEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessImportCallbackImplTest {

    @Mock
    private NotificationPort notificationPort;

    @InjectMocks
    private ProcessImportCallbackImpl useCase;

    @Test
    @DisplayName("Should send success notification event on success status")
    void shouldSendSuccessNotificationEventOnSuccessStatus() {
        UUID albumId = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();
        ProcessImportCallbackCommand command = new ProcessImportCallbackCommand(albumId, adminId, "SUCCESS", null);

        useCase.execute(command);

        NotificationEvent expectedEvent = new NotificationEvent(
                "IMPORT_STATUS",
                "SUCCESS",
                albumId,
                "The Album was Imported Successfully!"
        );

        verify(notificationPort).sendNotification(adminId, expectedEvent);
        verifyNoMoreInteractions(notificationPort);
    }

    @Test
    @DisplayName("Should send failure notification event with error message on failed status")
    void shouldSendFailureNotificationEventWithErrorMessageOnFailedStatus() {
        UUID albumId = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();
        String errorMessage = "Failed to download Google Photos album HTML";
        ProcessImportCallbackCommand command = new ProcessImportCallbackCommand(albumId, adminId, "FAILED", errorMessage);

        useCase.execute(command);

        NotificationEvent expectedEvent = new NotificationEvent(
                "IMPORT_STATUS",
                "FAILED",
                albumId,
                errorMessage
        );

        verify(notificationPort).sendNotification(adminId, expectedEvent);
        verifyNoMoreInteractions(notificationPort);
    }
}
