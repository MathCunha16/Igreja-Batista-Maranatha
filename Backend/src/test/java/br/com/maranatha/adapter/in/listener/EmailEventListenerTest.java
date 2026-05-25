package br.com.maranatha.adapter.in.listener;

import br.com.maranatha.application.event.email.EmailEnqueuedEvent;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.out.external.email.EmailPort;
import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.enums.EmailStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailEventListenerTest {

    @Mock
    private EmailLogRepositoryPort emailLogRepositoryPort;

    @Mock
    private EmailPort emailPort;

    @InjectMocks
    private EmailEventListener listener;

    @Test
    @DisplayName("Should process and send email successfully when EmailLog is found")
    void shouldProcessAndSendEmailSuccessfully() {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        EmailEnqueuedEvent event = new EmailEnqueuedEvent(logId);

        EmailLog emailLog = new EmailLog();
        emailLog.setId(logId);
        emailLog.changeStatusTo(EmailStatus.PENDING);

        when(emailLogRepositoryPort.findById(logId)).thenReturn(Optional.of(emailLog));
        doNothing().when(emailPort).sendEmail(emailLog);

        // ACT
        listener.handleEmailEnqueued(event);

        // ASSERT
        verify(emailLogRepositoryPort, times(1)).findById(logId);
        verify(emailPort, times(1)).sendEmail(emailLog);
        verify(emailLogRepositoryPort, times(2)).save(emailLog); // 1 for PROCESSING, 1 for SENT
        assertEquals(EmailStatus.SENT, emailLog.getStatus());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when EmailLog does not exist")
    void shouldThrowExceptionWhenEmailLogNotFound() {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        EmailEnqueuedEvent event = new EmailEnqueuedEvent(logId);

        when(emailLogRepositoryPort.findById(logId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> listener.handleEmailEnqueued(event));

        verify(emailLogRepositoryPort, times(1)).findById(logId);
        verifyNoInteractions(emailPort);
        verify(emailLogRepositoryPort, never()).save(any(EmailLog.class));
    }

    @Test
    @DisplayName("Should mark EmailLog as PENDING (for retry) when sending throws and attempts < 3")
    void shouldMarkAsPendingForRetryWhenSendingThrows() {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        EmailEnqueuedEvent event = new EmailEnqueuedEvent(logId);

        EmailLog emailLog = new EmailLog();
        emailLog.setId(logId);
        emailLog.changeStatusTo(EmailStatus.PENDING); // starts with 0 attempts

        when(emailLogRepositoryPort.findById(logId)).thenReturn(Optional.of(emailLog));
        doThrow(new RuntimeException("Connection timed out")).when(emailPort).sendEmail(emailLog);

        // ACT
        listener.handleEmailEnqueued(event);

        // ASSERT
        verify(emailLogRepositoryPort, times(1)).findById(logId);
        verify(emailPort, times(1)).sendEmail(emailLog);
        verify(emailLogRepositoryPort, times(2)).save(emailLog); // 1 for PROCESSING, 1 for PENDING (retry)
        assertEquals(EmailStatus.PENDING, emailLog.getStatus());
        assertEquals(1, emailLog.getAttempts());
        assertEquals("Connection timed out", emailLog.getErrorMessage());
    }

    @Test
    @DisplayName("Should mark EmailLog as FAILED when sending throws and attempts reach max (3)")
    void shouldMarkAsFailedWhenSendingThrowsAndMaxAttemptsReached() {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        EmailEnqueuedEvent event = new EmailEnqueuedEvent(logId);

        EmailLog emailLog = new EmailLog();
        emailLog.setId(logId);
        emailLog.changeStatusTo(EmailStatus.PENDING);
        emailLog.setAttempts(2); // starts with 2 attempts; next failure will make it 3

        when(emailLogRepositoryPort.findById(logId)).thenReturn(Optional.of(emailLog));
        doThrow(new RuntimeException("SMTP Connection refused")).when(emailPort).sendEmail(emailLog);

        // ACT
        listener.handleEmailEnqueued(event);

        // ASSERT
        verify(emailLogRepositoryPort, times(1)).findById(logId);
        verify(emailPort, times(1)).sendEmail(emailLog);
        verify(emailLogRepositoryPort, times(2)).save(emailLog); // 1 for PROCESSING, 1 for FAILED
        assertEquals(EmailStatus.FAILED, emailLog.getStatus());
        assertEquals(3, emailLog.getAttempts());
        assertEquals("SMTP Connection refused", emailLog.getErrorMessage());
    }
}
