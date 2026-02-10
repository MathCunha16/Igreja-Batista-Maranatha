package br.com.maranatha.application.port.out.persistence;

import br.com.maranatha.domain.model.Culto;
import org.springframework.data.domain.Page;

import java.util.Optional;
import java.util.UUID;

public interface CultoRepositoryPort {

    Optional<Culto> findById(UUID id);

    Culto save(Culto culto);

    Page<Culto> findAll(int page, int size);

    Page<Culto> search(String query, int page, int size);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
