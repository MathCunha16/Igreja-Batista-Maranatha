package br.com.maranatha.application.port.in.ministry;

import br.com.maranatha.domain.model.enums.MinistryRole;
import java.time.LocalDateTime;
import java.util.UUID;

public record MinistryMemberOutput(
        UUID userId,
        String fullName,
        String profileImageKey,
        MinistryRole role,
        LocalDateTime joinedAt
) {}