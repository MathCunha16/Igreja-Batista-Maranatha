package br.com.maranatha.adapter.in.web.event.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record UpdateEventRequest(
        @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
        String title,

        @Size(min = 5, message = "Description must be at least 5 characters")
        String description,

        @Size(min = 5, message = "Location must be at least 5 characters")
        String location,

        LocalDateTime startDate,

        LocalDateTime endDate
) {
}
