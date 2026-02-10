package br.com.maranatha.application.port.in.ministry;

import java.io.InputStream;
import java.util.UUID;

public record UpdateMinistryCommand(
    UUID ministryId,
    String name,
    String description,
    UUID leaderId,
    InputStream photoInputStream,
    String contentType,
    String fileName
) {
}
