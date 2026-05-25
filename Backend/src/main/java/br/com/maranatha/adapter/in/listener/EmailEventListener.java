package br.com.maranatha.adapter.in.listener;

import br.com.maranatha.application.event.email.EmailEnqueuedEvent;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.external.email.EmailPort;
import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.enums.EmailStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;

@Component
public class EmailEventListener {

    private final EmailLogRepositoryPort emailLogRepositoryPort;
    private final EmailPort emailPort;

    private final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(EmailEventListener.class);

    public EmailEventListener(EmailLogRepositoryPort emailLogRepositoryPort, EmailPort emailPort) {
        this.emailLogRepositoryPort = emailLogRepositoryPort;
        this.emailPort = emailPort;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async
    public void handleEmailEnqueued(EmailEnqueuedEvent event){
        EmailLog emailLog = emailLogRepositoryPort.findById(event.id())
                .orElseThrow(() -> new ResourceNotFoundException("Email-Log", event.id()));

        LocalDateTime now = LocalDateTime.now();

        emailLog.changeStatusTo(EmailStatus.PROCESSING);
        emailLog.setUpdatedAt(now);
        emailLogRepositoryPort.save(emailLog);
        try {
            emailPort.sendEmail(emailLog);
            emailLog.changeStatusTo(EmailStatus.SENT);
            emailLog.setErrorMessage(null);
            emailLog.setUpdatedAt(now);
            emailLogRepositoryPort.save(emailLog);
        } catch (Exception e) {
            emailLog.incrementAttempts();
            emailLog.changeStatusTo(EmailStatus.FAILED);
            if (emailLog.getAttempts() < 3){
                emailLog.changeStatusTo(EmailStatus.PENDING);
            }
            emailLog.setErrorMessage(e.getMessage());
            emailLog.setUpdatedAt(now);
            emailLogRepositoryPort.save(emailLog);

            logger.warn("Listener failed sending email: {}, attempts: {}", e.getMessage(), emailLog.getAttempts());
        }
    }
}
