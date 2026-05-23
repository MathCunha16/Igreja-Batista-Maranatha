package br.com.maranatha.application.port.out.external.email;

import jakarta.validation.constraints.Email;

public interface EmailPort {
    void sendEmail(Email email);
}