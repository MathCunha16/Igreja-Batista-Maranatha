package br.com.maranatha.application.port.in.auth;

public record ForgotPasswordCommand(
        String email
) {
}
