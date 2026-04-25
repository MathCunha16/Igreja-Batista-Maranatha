package br.com.maranatha.adapter.in.web.billing.dto;

import java.time.LocalDateTime;

public record PixViewResponse(
        String encodedImage,
        String payload,
        LocalDateTime expirationDate
) {
}
