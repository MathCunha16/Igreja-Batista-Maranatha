package br.com.maranatha.application.port.in.user;

import java.util.UUID;

public record UpdateUserCommand(
        UUID requesterId,
        String fullName,
        String email,
        String password,
        String phone,
        String cpf
) {
}
