package br.com.maranatha.adapter.out.persistence.notice;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataNoticeRepository extends JpaRepository<NoticeEntity, UUID> {
    
}
