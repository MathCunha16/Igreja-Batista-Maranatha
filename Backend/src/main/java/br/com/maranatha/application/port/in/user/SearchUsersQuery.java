package br.com.maranatha.application.port.in.user;

public record SearchUsersQuery(
        String searchTerm,
        int page,
        int size
) {
}
