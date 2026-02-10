package br.com.maranatha.domain.model;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.domain.model.base.BaseEntity;
import br.com.maranatha.domain.model.enums.MinistryRole;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Ministry extends BaseEntity {

    private UUID id;
    private String name;
    private List<MinistryMember> members;
    private String description;
    private UUID leaderId;
    private String imageKey;

    public Ministry() {
        // Empty constructor
    }

    public Ministry(UUID id, String name, List<MinistryMember> members, String description, UUID leaderId, String imageKey) {
        this.id = id;
        this.name = name;
        this.members = members;
        this.description = description;
        this.leaderId = leaderId;
        this.imageKey = imageKey;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<MinistryMember> getMembers() {
        return members;
    }

    public void setMembers(List<MinistryMember> members) {
        this.members = members;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UUID getLeaderId() {
        return leaderId;
    }

    public void setLeaderId(UUID leaderId) {
        this.leaderId = leaderId;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public boolean isMember(UUID userId) {
        if (this.members == null) return false;

        return this.members.stream()
                .anyMatch(member -> member.getUserId().equals(userId));
    }

    public void addMember(MinistryMember member) {
        if (this.members == null) {
            this.members = new ArrayList<>();
        }
        this.members.add(member);
    }

    public void removeMembers(List<UUID> userIdsToRemove) {
        if (this.members == null || this.members.isEmpty()) {
            return;
        }
        this.members.removeIf(member -> userIdsToRemove.contains(member.getUserId()));
    }

    public void updateMemberRole(UUID memberId, MinistryRole newRole) {
        if (members == null || members.isEmpty()) {
            throw new ResourceNotFoundException("User", memberId);
        }

        MinistryMember member = members.stream()
                .filter(m -> m.getUserId().equals(memberId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Ministry Member", memberId));

        if (member.getRole() == newRole) {
            return;
        }

        if (member.getRole() == MinistryRole.MINISTRY_LEADER && newRole != MinistryRole.MINISTRY_LEADER) {
            long leaderCount = members.stream()
                    .filter(m -> m.getRole() == MinistryRole.MINISTRY_LEADER)
                    .count();

            if (leaderCount <= 1) {
                throw new BusinessRuleException("Ministry must have at least one member with role Leader");
            }
        }

        member.setRole(newRole);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Ministry ministry = (Ministry) o;
        return Objects.equals(id, ministry.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
