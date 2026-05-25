package br.com.maranatha.adapter.in.scheduler;

import br.com.maranatha.application.port.out.external.email.EmailPort;
import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.enums.EmailStatus;
import org.slf4j.Logger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class EmailLogScheduler {

    private final EmailLogRepositoryPort emailLogRepositoryPort;
    private final EmailPort emailPort;

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(EmailLogScheduler.class);

    public EmailLogScheduler(EmailLogRepositoryPort emailLogRepositoryPort, EmailPort emailPort) {
        this.emailLogRepositoryPort = emailLogRepositoryPort;
        this.emailPort = emailPort;
    }

    /**
     * Scheduled job that acts as the Outbox pattern sweep.
     * Fetches pending emails that haven't exceeded the maximum retry limit,
     * transitions them to PROCESSING, and attempts delivery via the external provider.
     * In case of failure, it performs a double state transition (PROCESSING -> FAILED -> PENDING)
     * to strictly respect the state machine rules, keeping the email eligible for the next retry cycle.
     */
    @Scheduled(fixedDelay = 300000)
    public void processPendingEmails() {
        List<EmailLog> pendingEmails = emailLogRepositoryPort.findAllByStatusAndAttemptsLessThan(
                EmailStatus.PENDING,
                50,
                3
        );

        for (EmailLog emailLog : pendingEmails) {
            emailLog.changeStatusTo(EmailStatus.PROCESSING);
            LocalDateTime now = LocalDateTime.now();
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

                if (emailLog.getAttempts() < 3) {
                    emailLog.changeStatusTo(EmailStatus.PENDING);
                }

                emailLog.setErrorMessage(e.getMessage());
                emailLog.setUpdatedAt(now);
                emailLogRepositoryPort.save(emailLog);
                logger.warn("Failed sending email: {}, attempts: {}", e.getMessage(), emailLog.getAttempts());
            }
        }
    }
}
