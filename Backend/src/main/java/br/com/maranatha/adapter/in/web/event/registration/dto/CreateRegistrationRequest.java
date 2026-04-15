package br.com.maranatha.adapter.in.web.event.registration.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateRegistrationRequest(
        @NotNull
        UUID ticketId,
        @Size(max = 49, message = "Access code must be at most 49 characters")
        String accessCode
) {
}
