package br.com.maranatha.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import br.com.maranatha.domain.model.base.BaseEntity;

public class Notice extends BaseEntity {
    private UUID id;
    private String title;
    private String content;
    private String imageKey;
    private Boolean isHighlighted;
    private LocalDateTime publishedAt;
    private User createdBy;

    public Notice() {
    }

    public Notice(UUID id, String title, String content, String imageKey, Boolean isHighlighted,
            LocalDateTime publishedAt, User createdBy) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.imageKey = imageKey;
        this.isHighlighted = isHighlighted;
        this.publishedAt = publishedAt;
        this.createdBy = createdBy;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public Boolean getIsHighlighted() {
        return isHighlighted;
    }

    public void setIsHighlighted(Boolean isHighlighted) {
        this.isHighlighted = isHighlighted;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Notice notice = (Notice) o;
        return Objects.equals(id, notice.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
