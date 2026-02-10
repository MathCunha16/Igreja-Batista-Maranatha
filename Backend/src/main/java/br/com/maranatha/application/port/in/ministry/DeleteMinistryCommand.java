package br.com.maranatha.application.port.in.ministry;

import java.util.UUID;

public record DeleteMinistryCommand(
        UUID ministryId
) {
}
