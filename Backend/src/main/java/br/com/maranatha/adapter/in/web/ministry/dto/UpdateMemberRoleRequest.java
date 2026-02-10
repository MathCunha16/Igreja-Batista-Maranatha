package br.com.maranatha.adapter.in.web.ministry.dto;

import br.com.maranatha.domain.model.enums.MinistryRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(
        @NotNull(message = "Role is required")
        MinistryRole role
) {
}
