package br.com.maranatha.adapter.out.persistence.album.photo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataPhotoRepository extends JpaRepository<PhotoEntity, UUID> {
    Page<PhotoEntity> findAllByAlbum_Id(UUID albumId, Pageable pageable);
}
