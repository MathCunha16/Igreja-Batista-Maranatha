package br.com.maranatha.application.event.auth;

public record PasswordRecoveryEvent(
        String userFullName,
        String userEmail,
        String recoveryLink
) {
}
