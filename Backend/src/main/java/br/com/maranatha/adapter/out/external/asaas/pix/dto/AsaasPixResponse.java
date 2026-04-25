package br.com.maranatha.adapter.out.external.asaas.pix.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record AsaasPixResponse(
        String encodedImage,
        String payload,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime expirationDate
) {
}
