package br.com.maranatha.adapter.out.persistence.ministry;

import br.com.maranatha.domain.model.enums.MinistryRole;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "ministry_members")
public class MinistryMemberEntity {

    @EmbeddedId
    private MinistryMemberId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("ministryId")
    @JoinColumn(name = "ministry_id")
    private MinistryEntity ministry;

    @Enumerated(EnumType.STRING)
    private MinistryRole role;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public MinistryMemberEntity() {
        // Empty constructor
    }

    public MinistryMemberEntity(MinistryMemberId id, MinistryEntity ministry, MinistryRole role, LocalDateTime joinedAt, LocalDateTime updatedAt) {
        this.id = id;
        this.ministry = ministry;
        this.role = role;
        this.joinedAt = joinedAt;
        this.updatedAt = updatedAt;
    }

    public MinistryMemberId getId() {
        return id;
    }

    public void setId(MinistryMemberId id) {
        this.id = id;
    }

    public MinistryEntity getMinistry() {
        return ministry;
    }

    public void setMinistry(MinistryEntity ministry) {
        this.ministry = ministry;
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

    public UUID getUserId() {
        return id != null ? id.getUserId() : null;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        MinistryMemberEntity that = (MinistryMemberEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
