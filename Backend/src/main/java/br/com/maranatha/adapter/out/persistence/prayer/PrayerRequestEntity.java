package br.com.maranatha.adapter.out.persistence.prayer;

import br.com.maranatha.adapter.out.persistence.user.UserEntity;
import br.com.maranatha.domain.model.enums.PrayerStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "prayer_requests")
public class PrayerRequestEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Column(name = "author_name")
    private String authorName;

    @Column(name = "request_text", nullable = false, columnDefinition = "TEXT")
    private String requestText;

    @Column(name = "is_anonymous", nullable = false)
    private boolean isAnonymous = false; // false by default

    @Column(name = "is_private", nullable = false)
    private boolean isPrivate = true; // true by default

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PrayerStatus status = PrayerStatus.RECEIVED; // Received by default

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public PrayerRequestEntity() {
        // Empty constructor
    }

    public PrayerRequestEntity(UUID id, UserEntity user, String authorName, String requestText, boolean isPrivate, boolean isAnonymous, PrayerStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.authorName = authorName;
        this.requestText = requestText;
        this.isPrivate = isPrivate;
        this.isAnonymous = isAnonymous;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getRequestText() {
        return requestText;
    }

    public void setRequestText(String requestText) {
        this.requestText = requestText;
    }

    public boolean isAnonymous() {
        return isAnonymous;
    }

    public void setAnonymous(boolean anonymous) {
        isAnonymous = anonymous;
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
        PrayerRequestEntity that = (PrayerRequestEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
