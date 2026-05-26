package br.com.maranatha.adapter.out.persistence.album;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataAlbumRepository extends JpaRepository<AlbumEntity, UUID> {
    Optional<AlbumEntity> findByCulto_Id(UUID cultoId);

    Optional<AlbumEntity> findByEvent_Id(UUID eventId);
}
