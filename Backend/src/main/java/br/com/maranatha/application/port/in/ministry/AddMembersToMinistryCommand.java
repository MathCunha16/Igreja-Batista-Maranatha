package br.com.maranatha.application.port.in.ministry;

import java.util.List;
import java.util.UUID;

public record AddMembersToMinistryCommand(
        UUID ministryId,
        List<NewMinistryMemberInput> members
) {
}
