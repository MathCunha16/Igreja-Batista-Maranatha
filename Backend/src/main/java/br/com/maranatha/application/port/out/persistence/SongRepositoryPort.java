package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.Song;
import org.springframework.data.domain.Page;

import java.util.Optional;
import java.util.UUID;

public interface SongRepositoryPort {

    Optional<Song> findById(UUID id);

    Song save(Song song);

    Page<Song> findAll(int page, int size);

    Page<Song> search(String query, int page, int size);

    boolean existsById(UUID id);

    boolean existsByTitleAndArtist(String title, String artist);

    void deleteById(UUID id);
}
