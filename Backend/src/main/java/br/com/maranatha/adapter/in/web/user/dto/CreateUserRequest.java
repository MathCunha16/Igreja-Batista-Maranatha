package br.com.maranatha.adapter.in.web.user.dto;

public record CreateUserRequest(
        String fullName,
        String email,
        String password
) {
}
