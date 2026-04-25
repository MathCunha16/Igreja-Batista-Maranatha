package br.com.maranatha.application.port.in.album;

import java.io.InputStream;
import java.util.UUID;

public record CreateAlbumCommand(
        String title,
        String description,
        UUID cultoId,
        UUID eventId,
        String externalLinkUrl,
        InputStream photoInputStream,
        String contentType,
        String fileName
) {
}
