package br.com.maranatha.application.port.in.culto;

import java.util.UUID;

public record SetListItemCommand(
        UUID songId,
        Integer position
) {
}
