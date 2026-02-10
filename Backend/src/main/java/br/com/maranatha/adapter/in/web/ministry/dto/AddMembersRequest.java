package br.com.maranatha.adapter.in.web.ministry.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AddMembersRequest(
        @NotEmpty(message = "The member list cannot be empty")
        @Size(max = 50, message = "You can add at most 50 members at once")
        @Valid
        List<MemberRequestItem> members
) {
}
