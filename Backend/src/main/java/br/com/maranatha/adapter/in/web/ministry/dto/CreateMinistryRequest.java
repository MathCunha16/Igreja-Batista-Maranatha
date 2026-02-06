package br.com.maranatha.adapter.in.web.ministry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateMinistryRequest(
        @NotBlank
        @Size(min = 2, max = 100, message = "Name must be between 3 and 100 characters")
        String name,
        @NotBlank
        @Size(min = 5, max = 2000, message = "Description must be between 10 and 2000 characters")
        String description,
        @NotNull
        UUID leaderId
) {
}
