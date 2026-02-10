package br.com.maranatha.application.port.in.ministry;

import java.util.List;
import java.util.UUID;

public record RemoveMembersCommand(
        UUID ministryId,
        List<UUID> membersIds
) {
}
