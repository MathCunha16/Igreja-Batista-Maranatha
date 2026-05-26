package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.Photo;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PhotoRepositoryPort {

    Photo save(Photo photo);

    Optional<Photo> findById(UUID id);

    Page<Photo> findAllByAlbumId(UUID albumId,int page, int size);

    List<Photo> findAllByAlbumId(UUID albumId);

    boolean existsById(UUID id);

    boolean existsByAlbumId(UUID albumId);

    void deleteById(UUID id);
}
