package br.com.maranatha.adapter.out.persistence.ministry;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class MinistryMemberId implements Serializable {

    private UUID ministryId;
    private UUID userId;

    public MinistryMemberId() {
        // Empty constructor
    }

    public MinistryMemberId(UUID ministryId, UUID userId) {
        this.ministryId = ministryId;
        this.userId = userId;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MinistryMemberId that = (MinistryMemberId) o;
        return Objects.equals(ministryId, that.ministryId) &&
                Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ministryId, userId);
    }

}
