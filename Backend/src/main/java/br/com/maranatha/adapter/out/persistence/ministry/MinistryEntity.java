package br.com.maranatha.adapter.out.persistence.ministry;

import br.com.maranatha.adapter.out.persistence.base.BaseJpaEntity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "ministries")
public class MinistryEntity extends BaseJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany(mappedBy = "ministry", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<MinistryMemberEntity> members = new ArrayList<>();

    private String description;

    @Column(name = "leader_id")
    private UUID leaderId;

    @Column(name = "image_key")
    private String imageKey;

    public MinistryEntity() {
        // Empty constructor
    }

    public MinistryEntity(UUID id, String name, List<MinistryMemberEntity> members, String description, UUID leaderId, String imageKey) {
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

    public List<MinistryMemberEntity> getMembers() {
        return members;
    }

    public void setMembers(List<MinistryMemberEntity> members) {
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        MinistryEntity that = (MinistryEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
