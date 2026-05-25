package br.com.maranatha.adapter.out.external.email;

import br.com.maranatha.application.exception.ExternalServiceException;
import br.com.maranatha.application.port.out.external.email.EmailPort;
import br.com.maranatha.domain.model.EmailLog;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.UnsupportedEncodingException;

@Component
public class SpringMailAdapter implements EmailPort {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    private final Logger logger = LoggerFactory.getLogger(SpringMailAdapter.class);

    public SpringMailAdapter(JavaMailSender mailSender, SpringTemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Override
    public void sendEmail(EmailLog email) {
        Context context = new Context();
        context.setVariables(email.getTemplateVariables());

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, "utf-8");
            mimeMessage.setHeader("X-Mailin-custom", email.getId().toString());

            mimeMessageHelper.setTo(email.getRecipient());
            mimeMessageHelper.setSubject(email.getSubject());
            mimeMessageHelper.setFrom("contato@batistamaranatha.com.br", "Batista Maranatha");
            String htmlContent = templateEngine.process(email.getTemplateName(), context);
            mimeMessageHelper.setText(htmlContent, true);

            mailSender.send(mimeMessage);

        } catch (MessagingException | UnsupportedEncodingException | MailException e) {
            logger.error("Error building email to {}: {}", email.getRecipient(), e.getMessage());
            throw new ExternalServiceException("Error Trying to send email with external service", e);
        }
    }
}
