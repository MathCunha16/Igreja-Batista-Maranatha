package br.com.maranatha.adapter.out.persistence.prayer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataPrayerRequestRepository extends JpaRepository<PrayerRequestEntity, UUID> {

    Page<PrayerRequestEntity> findByIsPrivateFalseOrderByCreatedAtDesc(Pageable pageable);
}
