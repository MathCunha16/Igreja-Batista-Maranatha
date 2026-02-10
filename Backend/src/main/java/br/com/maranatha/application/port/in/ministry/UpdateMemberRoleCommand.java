package br.com.maranatha.application.port.in.ministry;

import br.com.maranatha.domain.model.enums.MinistryRole;

import java.util.UUID;

public record UpdateMemberRoleCommand(
        UUID ministryId,
        UUID memberId,
        MinistryRole role
) {
}
