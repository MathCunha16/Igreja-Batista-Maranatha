package br.com.maranatha.application.port.in.album.photo;

import java.util.UUID;

public record ProcessImportCallbackCommand(
        UUID albumId,
        UUID adminId,
        String status,
        String errorMessage
) {
}
