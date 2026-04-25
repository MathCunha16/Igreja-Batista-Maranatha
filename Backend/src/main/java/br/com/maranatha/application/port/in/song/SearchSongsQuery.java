package br.com.maranatha.application.port.in.song;

public record SearchSongsQuery(
        String searchTerm,
        int page,
        int size
) {
}
