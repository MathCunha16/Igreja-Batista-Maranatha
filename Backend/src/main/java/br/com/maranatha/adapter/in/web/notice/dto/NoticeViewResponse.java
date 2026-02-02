package br.com.maranatha.adapter.in.web.notice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record NoticeViewResponse(
        UUID id,
        String title,
        String content,
        String imageKey,
        Boolean isHighlighted,
        LocalDateTime createdAt
) {}
