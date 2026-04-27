package br.com.maranatha.adapter.out.persistence.culto;

import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.domain.model.Culto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class CultoPersistenceAdapter implements CultoRepositoryPort {

    private final SpringDataCultoRepository springDataCultoRepository;
    private final CultoMapper mapper;

    public CultoPersistenceAdapter(SpringDataCultoRepository springDataCultoRepository, CultoMapper mapper) {
        this.springDataCultoRepository = springDataCultoRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Culto> findById(UUID id) {
        return springDataCultoRepository.findByIdWithSetlist(id).map(mapper::toDomain);
    }

    @Override
    public Culto save(Culto culto) {
        CultoEntity entity = mapper.toEntity(culto);
        CultoEntity savedEntity = springDataCultoRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Page<Culto> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size).withSort(Sort.by("createdAt").descending());
        Page<CultoEntity> pageResult = springDataCultoRepository.findAll(pageable);
        return pageResult.map(mapper::toDomain);
    }

    @Override
    public Page<Culto> search(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CultoEntity> pageResult = springDataCultoRepository.search(query, pageable);
        return pageResult.map(mapper::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return springDataCultoRepository.existsById(id);
    }

    @Override
    public void deleteById(UUID id) {
        springDataCultoRepository.deleteById(id);
    }
}
