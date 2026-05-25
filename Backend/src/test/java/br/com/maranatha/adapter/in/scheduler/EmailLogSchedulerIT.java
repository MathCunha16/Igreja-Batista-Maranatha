package br.com.maranatha.adapter.in.scheduler;

import br.com.maranatha.adapter.out.persistence.email.EmailLogEntity;
import br.com.maranatha.adapter.out.persistence.email.SpringDataEmailLogRepository;
import br.com.maranatha.application.port.out.external.email.EmailPort;
import br.com.maranatha.domain.model.enums.EmailEventType;
import br.com.maranatha.domain.model.enums.EmailStatus;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@DisplayName("Integration Tests for EmailLogScheduler")
class EmailLogSchedulerIT extends BaseIntegrationTest {

    @Autowired
    private EmailLogScheduler emailLogScheduler;

    @MockitoBean
    private EmailPort emailPort;

    @Autowired
    private SpringDataEmailLogRepository emailLogRepository;

    @Test
    @DisplayName("Should process pending emails successfully and mark as SENT")
    void shouldProcessPendingEmailsSuccessfully() {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        createAndSaveEmailLog(logId, EmailStatus.PENDING, 0);

        doNothing().when(emailPort).sendEmail(any());

        // ACT
        emailLogScheduler.processPendingEmails();

        // ASSERT
        EmailLogEntity updatedLog = emailLogRepository.findById(logId).orElseThrow();
        assertEquals(EmailStatus.SENT, updatedLog.getStatus());
        assertEquals(0, updatedLog.getAttempts());
        verify(emailPort, times(1)).sendEmail(any());
    }

    @Test
    @DisplayName("Should retry failed emails by incrementing attempts and keeping status PENDING when attempts < 3")
    void shouldRetryFailedEmailsSuccessfully() {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        createAndSaveEmailLog(logId, EmailStatus.PENDING, 0);

        doThrow(new RuntimeException("Mail delivery timeout")).when(emailPort).sendEmail(any());

        // ACT
        emailLogScheduler.processPendingEmails();

        // ASSERT
        EmailLogEntity updatedLog = emailLogRepository.findById(logId).orElseThrow();
        assertEquals(EmailStatus.PENDING, updatedLog.getStatus(), "Log should return to PENDING state for next retry");
        assertEquals(1, updatedLog.getAttempts(), "Attempts count should be incremented to 1");
        assertEquals("Mail delivery timeout", updatedLog.getErrorMessage());
    }

    @Test
    @DisplayName("Should transition email to FAILED and stop retrying when maximum attempts reached (3)")
    void shouldMarkAsFailedWhenMaxAttemptsReached() {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        // Start with 2 attempts; next failure will make it 3
        createAndSaveEmailLog(logId, EmailStatus.PENDING, 2);

        doThrow(new RuntimeException("SMTP Connection refused")).when(emailPort).sendEmail(any());

        // ACT
        emailLogScheduler.processPendingEmails();

        // ASSERT
        EmailLogEntity updatedLog = emailLogRepository.findById(logId).orElseThrow();
        assertEquals(EmailStatus.FAILED, updatedLog.getStatus(), "Log status should stay FAILED when max retries are reached");
        assertEquals(3, updatedLog.getAttempts());
        assertEquals("SMTP Connection refused", updatedLog.getErrorMessage());
    }

    // Helper method
    private void createAndSaveEmailLog(UUID id, EmailStatus status, int attempts) {
        EmailLogEntity entity = new EmailLogEntity();
        entity.setId(id);
        entity.setRecipient("scheduler.test@example.com");
        entity.setSubject("Scheduler Subject");
        entity.setEventType(EmailEventType.PASSWORD_RECOVERY);
        entity.setTemplateName("email/password-recovery");
        entity.setTemplateVariables(Map.of("fullName", "Tester", "recoveryLink", "http://localhost/trocar-senha?token=abc"));
        entity.setStatus(status);
        entity.setAttempts(attempts);
        entity.setCreatedAt(LocalDateTime.now());
        emailLogRepository.save(entity);
    }
}
