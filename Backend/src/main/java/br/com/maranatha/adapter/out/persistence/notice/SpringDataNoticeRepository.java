package br.com.maranatha.adapter.out.persistence.notice;

import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataNoticeRepository extends JpaRepository<NoticeEntity, UUID> {

    @NonNull
    @EntityGraph(attributePaths = {"createdBy"})
    @Override
    Page<NoticeEntity> findAll (@NonNull Pageable pageable);
}
