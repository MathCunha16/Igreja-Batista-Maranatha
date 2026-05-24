package br.com.maranatha.application.port.out.external.email;

import br.com.maranatha.domain.model.EmailLog;

public interface EmailPort {
    void sendEmail(EmailLog email);
}