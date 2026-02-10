package br.com.maranatha.adapter.in.web.ministry.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record RemoveMembersRequest(
        @NotNull
        List<UUID> membersIds
) {
}
