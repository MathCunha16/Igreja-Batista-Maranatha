package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.Notice;
import org.springframework.data.domain.Page;

import java.util.Optional;
import java.util.UUID;

public interface NoticeRepositoryPort {
    Notice save(Notice notice);

    Optional<Notice> findById(UUID id);

    Page<Notice> findAll(int page, int size);

    void deleteById(UUID id);
}
