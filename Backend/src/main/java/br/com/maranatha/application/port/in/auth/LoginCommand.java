package br.com.maranatha.application.port.in.auth;

public record LoginCommand(
        String email,
        String password
) {
}
