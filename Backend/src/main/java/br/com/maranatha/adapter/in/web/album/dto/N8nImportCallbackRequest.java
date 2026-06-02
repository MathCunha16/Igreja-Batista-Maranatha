package br.com.maranatha.adapter.in.web.album.dto;

import java.util.UUID;

public record N8nImportCallbackRequest(
        UUID albumId,
        UUID adminId,
        String status, // "SUCCESS" or "FAILED"
        String errorMessage
) {
}
