package br.com.maranatha.adapter.in.listener;

import br.com.maranatha.application.event.email.EmailEnqueuedEvent;
import br.com.maranatha.application.event.user.UserRegisteredEvent;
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
public class UserEventListener {

    private final EmailLogRepositoryPort emailLogRepositoryPort;
    private final ApplicationEventPublisher publisher;

    public UserEventListener(EmailLogRepositoryPort emailLogRepositoryPort, ApplicationEventPublisher publisher) {
        this.emailLogRepositoryPort = emailLogRepositoryPort;
        this.publisher = publisher;
    }

    @EventListener
    public void handleUserRegisteredEvent(UserRegisteredEvent event) {
        EmailLog emailLog = new EmailLog();
        emailLog.setId(UUID.randomUUID());
        emailLog.setRecipient(event.createdUser().getEmail());
        emailLog.setSubject(EmailEventType.WELCOME_REGISTRATION.getDefaultSubject());
        emailLog.setEventType(EmailEventType.WELCOME_REGISTRATION);
        emailLog.setTemplateName(EmailEventType.WELCOME_REGISTRATION.getTemplateName());
        emailLog.setTemplateVariables(Map.of("fullName", event.createdUser().getFullName()));
        emailLog.changeStatusTo(EmailStatus.PENDING);
        emailLog.setCreatedAt(LocalDateTime.now());
        emailLogRepositoryPort.save(emailLog);
        publisher.publishEvent(new EmailEnqueuedEvent(emailLog.getId()));
    }
}
