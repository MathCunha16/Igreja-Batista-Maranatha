package br.com.maranatha.adapter.in.web.event.ticket.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateEventTicketRequest(
        @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
        String title,
        @Size(max = 200, message = "Description must be at most 200 characters")
        String description,
        @PositiveOrZero @DecimalMax("999999.99")
        BigDecimal price,
        @Min(1)
        int quantityTotal,
        boolean requiresAccessCode,
        @Size(min = 3, max = 49, message = "Access code must be between 3 and 49 characters")
        String accessCode
) {
}
