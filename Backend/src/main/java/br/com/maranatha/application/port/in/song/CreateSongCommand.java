package br.com.maranatha.application.port.in.song;

public record CreateSongCommand(
        String title,
        String artist
) {
}
