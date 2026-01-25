package br.com.maranatha.adapter.in.web.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ApiErrorResponse(
        int status,
        ErrorCode code,
        String message,
        LocalDateTime timestamp,
        List<ValidationError> errors
) {
    // Internal record to detail which field has an error
    public record ValidationError(String field, String message) {}
}
