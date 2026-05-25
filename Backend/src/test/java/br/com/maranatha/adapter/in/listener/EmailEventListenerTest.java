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
        verify(emailLogRepositoryPort, times(1)).save(emailLog);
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
    @DisplayName("Should mark EmailLog as FAILED when sending throws an exception")
    void shouldMarkAsFailedWhenSendingThrows() {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        EmailEnqueuedEvent event = new EmailEnqueuedEvent(logId);

        EmailLog emailLog = new EmailLog();
        emailLog.setId(logId);
        emailLog.changeStatusTo(EmailStatus.PENDING);

        when(emailLogRepositoryPort.findById(logId)).thenReturn(Optional.of(emailLog));
        doThrow(new RuntimeException("Connection timed out")).when(emailPort).sendEmail(emailLog);

        // ACT
        listener.handleEmailEnqueued(event);

        // ASSERT
        verify(emailLogRepositoryPort, times(1)).findById(logId);
        verify(emailPort, times(1)).sendEmail(emailLog);
        verify(emailLogRepositoryPort, times(1)).save(emailLog);
        assertEquals(EmailStatus.FAILED, emailLog.getStatus());
        assertEquals("Connection timed out", emailLog.getErrorMessage());
    }
}
