package br.com.maranatha.application.port.in.notice;

import java.io.InputStream;
import java.util.UUID;

public record UpdateNoticeCommand(
    UUID noticeId,
    String title,
    String content,
    Boolean isHighlighted,
    InputStream photoInputStream,
    String contentType,
    String fileName
) {
}
