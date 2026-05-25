package br.com.maranatha.adapter.in.listener;

import br.com.maranatha.application.event.email.EmailEnqueuedEvent;
import br.com.maranatha.application.event.user.UserRegisteredEvent;
import br.com.maranatha.application.port.out.persistence.EmailLogRepositoryPort;
import br.com.maranatha.domain.model.EmailLog;
import br.com.maranatha.domain.model.User;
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

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserEventListenerTest {

    @Mock
    private EmailLogRepositoryPort emailLogRepositoryPort;

    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private UserEventListener listener;

    @Test
    @DisplayName("Should create pending EmailLog and enqueue it when UserRegisteredEvent is handled")
    void shouldHandleUserRegisteredEventSuccessfully() {
        // ARRANGE
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName("Welcome Tester");
        user.setEmail("welcome@example.com");

        UserRegisteredEvent event = new UserRegisteredEvent(user);

        // ACT
        listener.handleUserRegisteredEvent(event);

        // ASSERT
        ArgumentCaptor<EmailLog> emailLogCaptor = ArgumentCaptor.forClass(EmailLog.class);
        verify(emailLogRepositoryPort, times(1)).save(emailLogCaptor.capture());

        EmailLog savedLog = emailLogCaptor.getValue();
        assertNotNull(savedLog);
        assertNotNull(savedLog.getId());
        assertEquals("welcome@example.com", savedLog.getRecipient());
        assertEquals(EmailStatus.PENDING, savedLog.getStatus());
        assertEquals(EmailEventType.WELCOME_REGISTRATION, savedLog.getEventType());
        assertEquals(EmailEventType.WELCOME_REGISTRATION.getDefaultSubject(), savedLog.getSubject());
        assertEquals(EmailEventType.WELCOME_REGISTRATION.getTemplateName(), savedLog.getTemplateName());
        assertEquals("Welcome Tester", savedLog.getTemplateVariables().get("fullName"));

        verify(publisher, times(1)).publishEvent(any(EmailEnqueuedEvent.class));
    }
}
