package br.com.maranatha.adapter.in.web.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateEventRequest(
        @NotBlank(message = "title is requeried")
        @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
        String title,

        @NotBlank
        @Size(min = 5, message = "Description must be at least 5 characters")
        String description,

        @NotBlank
        @Size(min = 5, message = "Location must be at least 5 characters")
        String location,

        @NotNull
        LocalDateTime startDate,

        LocalDateTime endDate

) {
}
