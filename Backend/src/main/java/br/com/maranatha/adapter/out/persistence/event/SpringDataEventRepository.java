package br.com.maranatha.adapter.out.persistence.event;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataEventRepository extends JpaRepository<EventEntity, UUID> {

    @Query("""
                SELECT e FROM EventEntity e
                WHERE (:term IS NULL OR :term = '' OR
                    LOWER(e.title) LIKE LOWER(CONCAT('%', :term, '%')) OR
                    LOWER(e.description) LIKE LOWER(CONCAT('%', :term, '%')))
                ORDER BY e.title ASC
    """)
    Page<EventEntity> search(@Param("term") String term, Pageable pageable);

    boolean existsBySlug(String slug);

    Optional<EventEntity> findBySlug(String slug);

    @Query("""
        SELECT e
        FROM EventEntity e
        ORDER BY
            CASE
                WHEN e.startDate >= :now THEN 0
                ELSE 1
            END ASC,
            CASE
                WHEN e.startDate >= :now THEN e.startDate
            END ASC,
            CASE
                WHEN e.startDate < :now THEN e.startDate
            END DESC
        """)
    Page<EventEntity> findAllOrderByUpcomingFirst(@Param("now") LocalDateTime now, Pageable pageable);
}
