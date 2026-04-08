package br.com.maranatha.application.port.in.culto;

public record SearchCultosQuery(
        String searchTerm,
        int page,
        int size
) {
}
