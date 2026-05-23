package br.com.maranatha.adapter.out.external.email;

import br.com.maranatha.application.port.out.external.email.EmailPort;
import jakarta.validation.constraints.Email;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.spring6.SpringTemplateEngine;

public class SpringMailAdapter implements EmailPort {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    public SpringMailAdapter(JavaMailSender mailSender, SpringTemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Override
    public void sendEmail(Email email) {

    }
}
