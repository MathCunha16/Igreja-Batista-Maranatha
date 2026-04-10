package br.com.maranatha.domain.model;

import br.com.maranatha.domain.model.base.BaseEntity;

import java.util.Objects;
import java.util.UUID;

public class Song extends BaseEntity {

    private UUID id;
    private String title;
    private String artist;

    public Song() {
        // Empty constructor
    }

    public Song(UUID id, String title, String artist) {
        this.id = id;
        this.title = title;
        this.artist = artist;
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

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Song song = (Song) o;
        return Objects.equals(id, song.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
