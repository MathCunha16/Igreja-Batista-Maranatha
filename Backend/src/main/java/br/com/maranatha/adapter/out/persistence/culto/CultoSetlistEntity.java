package br.com.maranatha.adapter.out.persistence.culto;

import br.com.maranatha.adapter.out.persistence.song.SongEntity;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "culto_setlists")
public class CultoSetlistEntity {

    @EmbeddedId
    private CultoSetListId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("cultoId")
    @JoinColumn(name = "culto_id")
    private CultoEntity culto;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("songId")
    @JoinColumn(name = "song_id")
    private SongEntity song;

    @Column(nullable = false)
    private int position;

    public CultoSetlistEntity(){
        // Empty constructor
    }

    public CultoSetlistEntity(CultoSetListId id, CultoEntity culto, SongEntity song, int position) {
        this.id = id;
        this.culto = culto;
        this.song = song;
        this.position = position;
    }

    public CultoSetListId getId() {
        return id;
    }

    public void setId(CultoSetListId id) {
        this.id = id;
    }

    public CultoEntity getCulto() {
        return culto;
    }

    public void setCulto(CultoEntity culto) {
        this.culto = culto;
    }

    public SongEntity getSong() {
        return song;
    }

    public void setSong(SongEntity song) {
        this.song = song;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        CultoSetlistEntity that = (CultoSetlistEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
