package br.com.maranatha.application.port.in.event;

import java.io.InputStream;
import java.time.LocalDateTime;

public record CreateEventCommand(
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
