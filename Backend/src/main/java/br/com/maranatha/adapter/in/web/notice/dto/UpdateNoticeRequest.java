package br.com.maranatha.adapter.in.web.notice.dto;


import org.hibernate.validator.constraints.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateNoticeRequest(
    @NotBlank
    @UUID
    java.util.UUID noticeId,

    @NotBlank
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    String title,

    @NotBlank
    String content,

    @NotBlank
    Boolean isHighlighted
) {
}
