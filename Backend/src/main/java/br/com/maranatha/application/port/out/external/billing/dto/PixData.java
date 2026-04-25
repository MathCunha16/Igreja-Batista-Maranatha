package br.com.maranatha.application.port.out.external.billing.dto;

import java.time.LocalDateTime;

public record PixData(
        String encodedImage,
        String payload,
        LocalDateTime expirationDate
) {
}
