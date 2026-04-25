package br.com.maranatha.application.port.in.culto;

import java.util.UUID;

public record AddSongToSetlistCommand(
        UUID cultoId,
        UUID songId,
        int position
) {
}
