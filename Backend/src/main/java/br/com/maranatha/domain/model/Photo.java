package br.com.maranatha.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Photo {

    private UUID id;
    private UUID albumId;
    private String url;
    private String caption;
    private int position;
    private LocalDateTime createdAt;

    public Photo() {
        // Empty constructor
    }

    public Photo(UUID id, UUID albumId, String url, String caption, int position, LocalDateTime createdAt) {
        this.id = id;
        this.albumId = albumId;
        this.url = url;
        this.caption = caption;
        this.position = position;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAlbumId() {
        return albumId;
    }

    public void setAlbumId(UUID albumId) {
        this.albumId = albumId;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Photo photo = (Photo) o;
        return Objects.equals(id, photo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
