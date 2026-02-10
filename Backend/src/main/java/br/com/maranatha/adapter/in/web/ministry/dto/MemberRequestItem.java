package br.com.maranatha.adapter.in.web.ministry.dto;

import br.com.maranatha.domain.model.enums.MinistryRole;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MemberRequestItem(
        @NotNull(message = "User Id is required")
        UUID userId,
        @NotNull(message = "Role is required")
        MinistryRole role
) {
}
