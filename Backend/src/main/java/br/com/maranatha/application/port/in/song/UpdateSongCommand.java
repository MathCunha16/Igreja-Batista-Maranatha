package br.com.maranatha.application.port.in.song;

import java.util.UUID;

public record UpdateSongCommand(
        UUID id,
        String title,
        String artist
) {
}
