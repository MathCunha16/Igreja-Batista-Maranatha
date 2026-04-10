package br.com.maranatha.adapter.out.persistence.culto;

import br.com.maranatha.adapter.out.persistence.base.BaseJpaEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Table(name = "cultos")
@Entity
public class CultoEntity extends BaseJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime date;

    private String description;

    @Column(name ="preacher_name", nullable = false)
    private String preacherName;

    @Column(name = "document_url")
    private String documentUrl;

    @Column(name = "youtube_video_id")
    private String youtubeVideoId;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    @OneToMany(mappedBy = "culto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CultoSetlistEntity> setlist = new ArrayList<>();

    public CultoEntity() {
        // Empty constructor
    }

    public CultoEntity(UUID id, String title, LocalDateTime date, String description, String preacherName, String documentUrl, String youtubeVideoId, String thumbnailUrl, List<CultoSetlistEntity> setlist) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.description = description;
        this.preacherName = preacherName;
        this.documentUrl = documentUrl;
        this.youtubeVideoId = youtubeVideoId;
        this.thumbnailUrl = thumbnailUrl;
        this.setlist = setlist;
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

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPreacherName() {
        return preacherName;
    }

    public void setPreacherName(String preacherName) {
        this.preacherName = preacherName;
    }

    public String getDocumentUrl() {
        return documentUrl;
    }

    public void setDocumentUrl(String documentUrl) {
        this.documentUrl = documentUrl;
    }

    public String getYoutubeVideoId() {
        return youtubeVideoId;
    }

    public void setYoutubeVideoId(String youtubeVideoId) {
        this.youtubeVideoId = youtubeVideoId;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public List<CultoSetlistEntity> getSetlist() {
        return setlist;
    }

    public void setSetlist(List<CultoSetlistEntity> setlist) {
        this.setlist = setlist;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        CultoEntity that = (CultoEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
