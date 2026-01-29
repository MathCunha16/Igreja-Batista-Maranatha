package br.com.maranatha.application.port.in.notice;

import java.util.UUID;

public record DeleteNoticeCommand(
    UUID noticeId
) {
    
}
