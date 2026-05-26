package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.Album;
import org.springframework.data.domain.Page;

import java.util.Optional;
import java.util.UUID;

public interface AlbumRepositoryPort {

    Album save(Album album);

    Page<Album> findAll(int page, int size);

    Optional<Album> findById(UUID id);

    boolean existsById(UUID id);

    void deleteById(UUID id);

    Optional<Album> findByCultoId(UUID cultoId);

    Optional<Album> findByEventId(UUID eventId);
}
