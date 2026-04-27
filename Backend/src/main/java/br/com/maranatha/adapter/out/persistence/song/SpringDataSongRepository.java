package br.com.maranatha.adapter.out.persistence.song;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface SpringDataSongRepository extends JpaRepository<SongEntity, UUID> {

    @Query("""
               SELECT s FROM SongEntity s
               WHERE (CAST(:term AS text) IS NULL OR :term = '' OR
                     LOWER(s.title) LIKE LOWER(CONCAT('%', :term, '%')) OR
                     LOWER(s.artist) LIKE LOWER(CONCAT('%', :term, '%')))
               ORDER BY s.title ASC
    """)
    Page<SongEntity> search(@Param("term") String term, Pageable pageable);

    boolean existsByTitleIgnoreCaseAndArtistIgnoreCase(String title, String artist);
}
