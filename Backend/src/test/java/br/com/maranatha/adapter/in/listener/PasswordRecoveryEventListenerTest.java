package br.com.maranatha.adapter.in.listener;

import br.com.maranatha.application.event.auth.PasswordRecoveryEvent;
import br.com.maranatha.application.event.email.EmailEnqueuedEvent;
import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.enums.EmailEventType;
import br.com.maranatha.domain.model.enums.EmailStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordRecoveryEventListenerTest {

    @Mock
    private EmailLogRepositoryPort emailLogRepositoryPort;

    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private PasswordRecoveryEventListener listener;

    @Test
    @DisplayName("Should save EmailLog and publish EmailEnqueuedEvent when PasswordRecoveryEvent is handled")
    void shouldHandlePasswordRecoveryEventSuccessfully() {
        // ARRANGE
        String fullName = "User Test";
        String email = "user@example.com";
        String recoveryLink = "http://localhost:3000/trocar-senha?token=abc";
        PasswordRecoveryEvent event = new PasswordRecoveryEvent(fullName, email, recoveryLink);

        // ACT
        listener.handlePasswordRecoveryEvent(event);

        // ASSERT
        ArgumentCaptor<EmailLog> emailLogCaptor = ArgumentCaptor.forClass(EmailLog.class);
        verify(emailLogRepositoryPort, times(1)).save(emailLogCaptor.capture());

        EmailLog savedLog = emailLogCaptor.getValue();
        assertNotNull(savedLog);
        assertNotNull(savedLog.getId());
        assertEquals(email, savedLog.getRecipient());
        assertEquals(EmailStatus.PENDING, savedLog.getStatus());
        assertEquals(EmailEventType.PASSWORD_RECOVERY, savedLog.getEventType());
        assertEquals(EmailEventType.PASSWORD_RECOVERY.getDefaultSubject(), savedLog.getSubject());
        assertEquals(EmailEventType.PASSWORD_RECOVERY.getTemplateName(), savedLog.getTemplateName());
        assertEquals(fullName, savedLog.getTemplateVariables().get("fullName"));
        assertEquals(recoveryLink, savedLog.getTemplateVariables().get("recoveryLink"));

        verify(publisher, times(1)).publishEvent(any(EmailEnqueuedEvent.class));
    }
}
