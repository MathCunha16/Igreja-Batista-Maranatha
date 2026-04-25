package br.com.maranatha.domain.model;

import br.com.maranatha.domain.model.base.BaseEntity;

import java.util.Objects;
import java.util.UUID;

public class Album extends BaseEntity {

    private UUID id;
    private String title;
    private String description;
    private String coverPhotoUrl;
    private UUID cultoId;
    private UUID eventId;
    private String externalLinkUrl;

    public Album() {
        // Empty constructor
    }

    public Album(UUID id, String title, String description, String coverPhotoUrl, UUID cultoId, UUID eventId, String externalLinkUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.coverPhotoUrl = coverPhotoUrl;
        this.cultoId = cultoId;
        this.eventId = eventId;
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

    public UUID getCultoId() {
        return cultoId;
    }

    public void setCultoId(UUID cultoId) {
        this.cultoId = cultoId;
    }

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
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
        Album album = (Album) o;
        return Objects.equals(id, album.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
