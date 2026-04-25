package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.Photo;
import org.springframework.data.domain.Page;

import java.util.Optional;
import java.util.UUID;

public interface PhotoRepositoryPort {

    Photo save(Photo photo);

    Optional<Photo> findById(UUID id);

    Page<Photo> findAllByAlbumId(UUID albumId,int page, int size);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
