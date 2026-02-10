package br.com.maranatha.application.port.in.ministry;

import br.com.maranatha.domain.model.enums.MinistryRole;

import java.util.UUID;

public record NewMinistryMemberInput(
        UUID userId,
        MinistryRole role
) {
}