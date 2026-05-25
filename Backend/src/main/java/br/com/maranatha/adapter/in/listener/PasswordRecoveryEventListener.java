package br.com.maranatha.adapter.in.listener;

import br.com.maranatha.application.event.auth.PasswordRecoveryEvent;
import br.com.maranatha.application.event.email.EmailEnqueuedEvent;
import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.enums.EmailEventType;
import br.com.maranatha.domain.model.enums.EmailStatus;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Component
public class PasswordRecoveryEventListener {

    private final EmailLogRepositoryPort emailLogRepositoryPort;
    private final ApplicationEventPublisher publisher;

    public PasswordRecoveryEventListener(EmailLogRepositoryPort emailLogRepositoryPort, ApplicationEventPublisher publisher) {
        this.emailLogRepositoryPort = emailLogRepositoryPort;
        this.publisher = publisher;
    }

    @EventListener
    public void handlePasswordRecoveryEvent(PasswordRecoveryEvent event){
        EmailLog emailLog = new EmailLog();
        emailLog.setId(UUID.randomUUID());
        emailLog.setCreatedAt(LocalDateTime.now());
        emailLog.changeStatusTo(EmailStatus.PENDING);
        emailLog.setEventType(EmailEventType.PASSWORD_RECOVERY);
        emailLog.setSubject(EmailEventType.PASSWORD_RECOVERY.getDefaultSubject());
        emailLog.setTemplateName(EmailEventType.PASSWORD_RECOVERY.getTemplateName());
        emailLog.setRecipient(event.userEmail());
        emailLog.setTemplateVariables(Map.of(
                "fullName", event.userFullName(),
                "recoveryLink", event.recoveryLink())
        );
        emailLogRepositoryPort.save(emailLog);
        publisher.publishEvent(new EmailEnqueuedEvent(emailLog.getId()));
    }
}
