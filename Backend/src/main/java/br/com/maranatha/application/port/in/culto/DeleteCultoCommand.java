package br.com.maranatha.application.port.in.culto;

import java.util.UUID;

public record DeleteCultoCommand(
        UUID cultoId,
        boolean shouldDeleteAlbum
) {
}
