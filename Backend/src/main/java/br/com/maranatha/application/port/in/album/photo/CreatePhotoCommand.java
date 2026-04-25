package br.com.maranatha.application.port.in.album.photo;

import java.io.InputStream;
import java.util.UUID;

public record CreatePhotoCommand(
        UUID albumId,
        String caption,
        InputStream photoInputStream,
        String contentType,
        String fileName
) {
}
