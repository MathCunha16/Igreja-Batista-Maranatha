package br.com.maranatha.application.port.in.event;

import java.util.UUID;

public record UpdateEventStatusCommand(
        UUID id,
        boolean active
) {
}
