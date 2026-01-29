package br.com.maranatha.application.port.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.maranatha.domain.model.Notice;

public interface NoticeRepositoryPort {
    Notice save(Notice notice);

    Optional<Notice> findById(UUID id);

    List<Notice> findAll();

    void deleteById(UUID id);
}
