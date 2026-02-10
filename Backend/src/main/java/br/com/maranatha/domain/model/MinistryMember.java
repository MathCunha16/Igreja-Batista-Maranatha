package br.com.maranatha.domain.model;

import br.com.maranatha.domain.model.enums.MinistryRole;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class MinistryMember {

    private UUID ministryId;
    private UUID userId;
    private MinistryRole role;
    private LocalDateTime joinedAt;
    private LocalDateTime updatedAt;

    public MinistryMember() {
        // Empty constructor
    }

    public MinistryMember(UUID ministryId, UUID userId, MinistryRole role, LocalDateTime updatedAt, LocalDateTime joinedAt) {
        this.ministryId = ministryId;
        this.userId = userId;
        this.role = role;
        this.updatedAt = updatedAt;
        this.joinedAt = joinedAt;
    }

    public UUID getMinistryId() {
        return ministryId;
    }

    public void setMinistryId(UUID ministryId) {
        this.ministryId = ministryId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public MinistryRole getRole() {
        return role;
    }

    public void setRole(MinistryRole role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        MinistryMember that = (MinistryMember) o;
        return Objects.equals(ministryId, that.ministryId) && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ministryId, userId);
    }
}
