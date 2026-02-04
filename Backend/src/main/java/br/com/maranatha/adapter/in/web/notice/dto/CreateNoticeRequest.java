package br.com.maranatha.adapter.in.web.notice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateNoticeRequest(
        @NotBlank
        @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
        String title,

        @NotBlank
        @Size(min = 5, message = "Content must be at least 5 characters")
        String content,

        @NotNull(message = "Highlighted info is required")
        Boolean isHighlighted
) {
    
}
