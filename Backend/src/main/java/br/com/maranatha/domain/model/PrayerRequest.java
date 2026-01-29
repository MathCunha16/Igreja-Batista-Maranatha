package br.com.maranatha.domain.model;

import br.com.maranatha.domain.model.enums.PrayerStatus;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class PrayerRequest {

    private UUID id;
    private UUID userId;
    private String authorName;
    private String requestText;
    private boolean isAnonymous;
    private boolean isPrivate;
    private PrayerStatus status;
    private LocalDateTime createdAt;

    public PrayerRequest() {
        // Empty constructor
    }

    public PrayerRequest(UUID id, UUID userId, String authorName, String requestText, boolean isAnonymous, boolean isPrivate, PrayerStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.authorName = authorName;
        this.requestText = requestText;
        this.isAnonymous = isAnonymous;
        this.isPrivate = isPrivate;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public boolean isAnonymous() {
        return isAnonymous;
    }

    public void setAnonymous(boolean anonymous) {
        isAnonymous = anonymous;
    }

    public String getRequestText() {
        return requestText;
    }

    public void setRequestText(String requestText) {
        this.requestText = requestText;
    }

    public PrayerStatus getStatus() {
        return status;
    }

    public void setStatus(PrayerStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean aPrivate) {
        isPrivate = aPrivate;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PrayerRequest that = (PrayerRequest) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
