package br.com.maranatha.application.port.in.auth;

public record ResetPasswordCommand(
        String token,
        String newPassword
) {
}
