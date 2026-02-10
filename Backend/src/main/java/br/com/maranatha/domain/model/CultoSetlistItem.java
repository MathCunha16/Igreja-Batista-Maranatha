package br.com.maranatha.domain.model;

import java.util.Objects;
import java.util.UUID;

public class CultoSetlistItem {
    private UUID cultoId;
    private UUID songId;
    private int position;
    private Song song;

    public CultoSetlistItem(){
        // Empty constructor
    }

    public CultoSetlistItem(UUID cultoId, UUID songId, int position) {
        this.cultoId = cultoId;
        this.songId = songId;
        this.position = position;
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

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public Song getSong() {
        return song;
    }

    public void setSong(Song song) {
        this.song = song;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        CultoSetlistItem that = (CultoSetlistItem) o;
        return Objects.equals(cultoId, that.cultoId) && Objects.equals(songId, that.songId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cultoId, songId);
    }
}
