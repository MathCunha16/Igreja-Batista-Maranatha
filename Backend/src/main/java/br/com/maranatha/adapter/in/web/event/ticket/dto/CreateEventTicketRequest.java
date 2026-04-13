package br.com.maranatha.adapter.in.web.event.ticket.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateEventTicketRequest(
        @NotBlank
        @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
        String title,
        @Size(max = 200, message = "Description must be at most 200 characters")
        String description,
        @NotNull @PositiveOrZero @DecimalMax("999999.99")
        BigDecimal price,
        @Min(1)
        int quantityTotal,
        boolean requiresAccessCode,
        @Size(min = 3, max = 49, message = "Access code must be between 3 and 49 characters")
        String accessCode
) {
}
