package br.com.maranatha.adapter.out.persistence.culto;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class CultoSetListId implements Serializable {
    private UUID cultoId;
    private UUID songId;

    public CultoSetListId(){
        // empty constructor
    }

    public CultoSetListId(UUID cultoId, UUID songId) {
        this.cultoId = cultoId;
        this.songId = songId;
    }

    public UUID getCultoId() {
        return cultoId;
    }

    public void setCultoId(UUID cultoId) {
        this.cultoId = cultoId;
    }

    public UUID getSongId() {
        return songId;
    }

    public void setSongId(UUID songId) {
        this.songId = songId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        CultoSetListId that = (CultoSetListId) o;
        return Objects.equals(cultoId, that.cultoId) && Objects.equals(songId, that.songId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cultoId, songId);
    }
}
