package br.com.maranatha.adapter.out.persistence.culto;

import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataCultoRepository extends JpaRepository<CultoEntity, UUID> {

    @NonNull
    @Override
    Page<CultoEntity> findAll(@NonNull Pageable pageable);

    @NonNull
    @EntityGraph(attributePaths = { "setlist", "setlist.song" })
    @Query("SELECT c FROM CultoEntity c WHERE c.id = :id")
    Optional<CultoEntity> findByIdWithSetlist(@Param("id") UUID id);

    @Query("""
                   SELECT c FROM CultoEntity c
                   WHERE (CAST(:term AS text) IS NULL OR CAST(:term AS text) = '' OR
                         LOWER(c.title) LIKE LOWER(CONCAT('%', CAST(:term AS text), '%')) OR
                         LOWER(c.preacherName) LIKE LOWER(CONCAT('%', CAST(:term AS text), '%')))
                   ORDER BY c.date DESC
            """)
    Page<CultoEntity> search(@Param("term") String term, Pageable pageable);
}