package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.application.port.in.ministry.MinistryMemberOutput;
import br.com.maranatha.domain.model.Ministry;
import org.springframework.data.domain.Page;

import java.util.Optional;
import java.util.UUID;

public interface MinistryRepositoryPort {

    Ministry save(Ministry ministry);

    Optional<Ministry> findById(UUID id);

    Page<Ministry> findAll(int page, int size);

    Page<Ministry> findByMemberUserId(UUID userId, int page, int size);

    Page<MinistryMemberOutput> findMembersByMinistryId(UUID ministryId, int page, int size);

    void deleteById(UUID id);

    boolean existsByName(String name);

    boolean existsById(UUID id);
}