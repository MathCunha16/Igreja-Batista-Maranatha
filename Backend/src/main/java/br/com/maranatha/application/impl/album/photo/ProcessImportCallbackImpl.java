package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.port.in.album.photo.ProcessImportCallbackCommand;
import br.com.maranatha.application.port.in.album.photo.ProcessImportCallbackUseCase;
import br.com.maranatha.application.port.out.notification.NotificationPort;
import br.com.maranatha.application.port.out.notification.dto.NotificationEvent;

public class ProcessImportCallbackImpl implements ProcessImportCallbackUseCase {

    private final NotificationPort notificationPort;

    public ProcessImportCallbackImpl(NotificationPort notificationPort) {
        this.notificationPort = notificationPort;
    }

    @Override
    public void execute(ProcessImportCallbackCommand command) {

        String message = "SUCCESS".equalsIgnoreCase(command.status())
                ? "The Album was Imported Successfully!"
                : command.errorMessage();

        NotificationEvent notificationEvent = new NotificationEvent(
                "IMPORT_STATUS",
                command.status(),
                command.albumId(),
                message
        );

        notificationPort.sendNotification(command.adminId(), notificationEvent);
    }
}
