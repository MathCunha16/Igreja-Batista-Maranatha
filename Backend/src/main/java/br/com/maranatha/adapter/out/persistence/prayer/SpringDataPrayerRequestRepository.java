package br.com.maranatha.adapter.out.persistence.prayer;

import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataPrayerRequestRepository extends JpaRepository<PrayerRequestEntity, UUID> {

    @EntityGraph(attributePaths = "user")
    Page<PrayerRequestEntity> findByIsPrivateFalseOrderByCreatedAtDesc(Pageable pageable);

    @Override
    @NonNull
    @EntityGraph(attributePaths = "user")
    Page<PrayerRequestEntity> findAll (@NonNull Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Page<PrayerRequestEntity> findByUser_IdOrderByCreatedAtDesc(UUID userid, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "user")
    @NonNull
    Optional<PrayerRequestEntity> findById(@NonNull UUID id);
}