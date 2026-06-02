package br.com.maranatha.application.port.in.album.photo;

import java.util.UUID;

public record ImportGooglePhotosCommand(
        UUID albumId,
        String googlePhotosUrl,
        UUID adminId
) {
}
