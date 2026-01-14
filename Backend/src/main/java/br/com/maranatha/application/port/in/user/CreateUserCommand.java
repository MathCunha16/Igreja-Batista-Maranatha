package br.com.maranatha.application.port.in.user;

public record CreateUserCommand(
        String fullName,
        String email,
        String password
) {
}
