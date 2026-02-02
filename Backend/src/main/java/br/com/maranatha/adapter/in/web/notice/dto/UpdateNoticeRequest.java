package br.com.maranatha.adapter.in.web.notice.dto;


import jakarta.validation.constraints.Size;

public record UpdateNoticeRequest(
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    String title,

    String content,

    Boolean isHighlighted
) {
}
