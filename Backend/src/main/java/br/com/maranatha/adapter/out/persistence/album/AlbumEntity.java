package br.com.maranatha.adapter.out.persistence.album;

import br.com.maranatha.adapter.out.persistence.base.BaseJpaEntity;
import br.com.maranatha.adapter.out.persistence.culto.CultoEntity;
import br.com.maranatha.adapter.out.persistence.event.EventEntity;
import jakarta.persistence.*;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "albums")
public class AlbumEntity extends BaseJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(name = "cover_photo_url")
    private String coverPhotoUrl;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "culto_id")
    private CultoEntity culto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private EventEntity event;

    @Column(name = "external_link_url")
    private String externalLinkUrl;

    public AlbumEntity() {
        // Empty constructor
    }

    public AlbumEntity(UUID id, String title, String description, String coverPhotoUrl, CultoEntity culto, EventEntity event, String externalLinkUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.coverPhotoUrl = coverPhotoUrl;
        this.culto = culto;
        this.event = event;
        this.externalLinkUrl = externalLinkUrl;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverPhotoUrl() {
        return coverPhotoUrl;
    }

    public void setCoverPhotoUrl(String coverPhotoUrl) {
        this.coverPhotoUrl = coverPhotoUrl;
    }

    public CultoEntity getCulto() {
        return culto;
    }

    public void setCulto(CultoEntity culto) {
        this.culto = culto;
    }

    public EventEntity getEvent() {
        return event;
    }

    public void setEvent(EventEntity event) {
        this.event = event;
    }

    public String getExternalLinkUrl() {
        return externalLinkUrl;
    }

    public void setExternalLinkUrl(String externalLinkUrl) {
        this.externalLinkUrl = externalLinkUrl;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        AlbumEntity that = (AlbumEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
