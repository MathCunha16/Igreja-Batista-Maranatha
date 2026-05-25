package br.com.maranatha.application.impl.email;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.enums.EmailStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessEmailWebhookImplTest {

    @Mock
    private EmailLogRepositoryPort emailLogRepositoryPort;

    @InjectMocks
    private ProcessEmailWebhookImpl useCase;

    @ParameterizedTest
    @CsvSource({
            "delivered, SENT, DELIVERED",
            "unsubscribed, DELIVERED, UNSUBSCRIBED",
            "invalid_email, PENDING, INVALID",
            "blocked, SENT, BLOCKED",
            "deferred, SENT, DEFERRED",
            "hard_bounce, SENT, HARD_BOUNCE",
            "soft_bounce, SENT, SOFT_BOUNCE"
    })
    @DisplayName("Should update email log status correctly according to webhook event")
    void shouldUpdateStatusCorrectly(String eventType, EmailStatus initialStatus, EmailStatus expectedStatus) {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        EmailLog emailLog = new EmailLog();
        emailLog.setId(logId);
        emailLog.setStatus(initialStatus);

        when(emailLogRepositoryPort.findById(logId)).thenReturn(Optional.of(emailLog));

        // ACT
        useCase.processWebhook(logId, eventType);

        // ASSERT
        verify(emailLogRepositoryPort, times(1)).findById(logId);
        verify(emailLogRepositoryPort, times(1)).save(emailLog);
        assertEquals(expectedStatus, emailLog.getStatus());
    }

    @Test
    @DisplayName("Should log error and not save log when event type is unknown")
    void shouldDoNothingWhenEventIsUnknown() {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        EmailLog emailLog = new EmailLog();
        emailLog.setId(logId);
        emailLog.setStatus(EmailStatus.SENT);

        when(emailLogRepositoryPort.findById(logId)).thenReturn(Optional.of(emailLog));

        // ACT
        useCase.processWebhook(logId, "unknown_event");

        // ASSERT
        verify(emailLogRepositoryPort, times(1)).findById(logId);
        verify(emailLogRepositoryPort, never()).save(any(EmailLog.class));
        assertEquals(EmailStatus.SENT, emailLog.getStatus(), "Status should remain unchanged");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when EmailLog does not exist")
    void shouldThrowExceptionWhenLogNotFound() {
        // ARRANGE
        UUID logId = UUID.randomUUID();

        when(emailLogRepositoryPort.findById(logId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> useCase.processWebhook(logId, "delivered"));

        verify(emailLogRepositoryPort, times(1)).findById(logId);
        verify(emailLogRepositoryPort, never()).save(any(EmailLog.class));
    }
}
