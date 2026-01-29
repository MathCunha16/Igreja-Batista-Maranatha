package br.com.maranatha.application.port.in.notice;

import java.io.InputStream;
import java.util.UUID;

public record CreateNoticeCommand(
    String title,
    String content,
    Boolean isHighlighted,
    UUID userId,
    InputStream photoInputStream,
    String contentType,
    String fileName
) {
    
}
