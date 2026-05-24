package br.com.maranatha.adapter.in.listener;

import br.com.maranatha.application.event.email.EmailEnqueuedEvent;
import br.com.maranatha.application.event.user.UserRegisteredEvent;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.external.email.EmailPort;
import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.enums.EmailEventType;
import br.com.maranatha.domain.model.enums.EmailStatus;
import org.slf4j.Logger;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Component
public class UserEventListener {

    private final EmailLogRepositoryPort emailLogRepositoryPort;
    private final EmailPort emailPort;
    private final ApplicationEventPublisher publisher;

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(UserEventListener.class);

    public UserEventListener(EmailLogRepositoryPort emailLogRepositoryPort, EmailPort emailPort, ApplicationEventPublisher publisher) {
        this.emailLogRepositoryPort = emailLogRepositoryPort;
        this.emailPort = emailPort;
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

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async
    public void handleEmailEnqueued(EmailEnqueuedEvent event){
        EmailLog emailLog = emailLogRepositoryPort.findById(event.id())
                .orElseThrow(() -> new ResourceNotFoundException("Email-Log", event.id()));

        LocalDateTime now = LocalDateTime.now();

        emailLog.changeStatusTo(EmailStatus.PROCESSING);
        emailLog.setUpdatedAt(now);
        try {
            emailPort.sendEmail(emailLog);
            emailLog.changeStatusTo(EmailStatus.SENT);
            emailLog.setUpdatedAt(now);
            emailLogRepositoryPort.save(emailLog);
        } catch (Exception e) {
            emailLog.changeStatusTo(EmailStatus.FAILED);
            emailLog.setErrorMessage(e.getMessage());
            emailLog.setUpdatedAt(now);
            emailLogRepositoryPort.save(emailLog);

            logger.warn("Listener failed sending email: {}, Scheduler will try to send again soon", e.getMessage());
        }
    }
}
