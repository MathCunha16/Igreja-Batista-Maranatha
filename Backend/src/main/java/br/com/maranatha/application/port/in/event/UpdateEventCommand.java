package br.com.maranatha.application.port.in.event;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.UUID;

public record UpdateEventCommand(
        UUID id,
        String title,
        String description,
        String location,
        LocalDateTime startDate,
        LocalDateTime endDate,
        InputStream photoInputStream,
        String contentType,
        String fileName
) {
}
