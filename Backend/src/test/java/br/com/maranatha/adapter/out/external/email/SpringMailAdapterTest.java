package br.com.maranatha.adapter.out.external.email;

import br.com.maranatha.application.exception.ExternalServiceException;
import br.com.maranatha.domain.model.EmailLog;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpringMailAdapterTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private SpringTemplateEngine templateEngine;

    @InjectMocks
    private SpringMailAdapter adapter;

    @Test
    @DisplayName("Should build MimeMessage and send email successfully")
    void shouldSendEmailSuccessfully() throws Exception {
        // ARRANGE
        UUID logId = UUID.randomUUID();
        EmailLog emailLog = new EmailLog();
        emailLog.setId(logId);
        emailLog.setRecipient("recipient@example.com");
        emailLog.setSubject("Visual Confirmation Test");
        emailLog.setTemplateName("welcome-template");
        emailLog.setTemplateVariables(Map.of("fullName", "John Doe"));

        MimeMessage mimeMessage = new MimeMessage((jakarta.mail.Session) null);

        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateEngine.process(eq("welcome-template"), any(Context.class))).thenReturn("<html>Welcome!</html>");

        // ACT
        adapter.sendEmail(emailLog);

        // ASSERT
        verify(mailSender, times(1)).createMimeMessage();
        verify(templateEngine, times(1)).process(eq("welcome-template"), any(Context.class));
        verify(mailSender, times(1)).send(mimeMessage);

        assertEquals("recipient@example.com", mimeMessage.getRecipients(MimeMessage.RecipientType.TO)[0].toString());
        assertEquals("Visual Confirmation Test", mimeMessage.getSubject());
        assertEquals(logId.toString(), mimeMessage.getHeader("X-Mailin-custom")[0]);
    }

    @Test
    @DisplayName("Should throw ExternalServiceException when mail sender throws exception")
    void shouldThrowExternalServiceExceptionWhenMailSenderThrows() throws Exception {
        // ARRANGE
        EmailLog emailLog = new EmailLog();
        emailLog.setId(UUID.randomUUID());
        emailLog.setRecipient("recipient@example.com");
        emailLog.setSubject("Subject");
        emailLog.setTemplateName("template");

        MimeMessage mimeMessage = new MimeMessage((jakarta.mail.Session) null);

        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateEngine.process(eq("template"), any(Context.class))).thenReturn("<html>Content</html>");
        doThrow(new org.springframework.mail.MailSendException("SMTP server down")).when(mailSender).send(mimeMessage);

        // ACT & ASSERT
        assertThrows(ExternalServiceException.class, () -> adapter.sendEmail(emailLog));
    }
}
