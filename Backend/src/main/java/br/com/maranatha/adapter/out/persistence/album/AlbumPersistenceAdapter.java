package br.com.maranatha.adapter.out.persistence.album;

import br.com.maranatha.adapter.out.persistence.culto.CultoEntity;
import br.com.maranatha.adapter.out.persistence.event.EventEntity;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.domain.model.Album;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AlbumPersistenceAdapter implements AlbumRepositoryPort {

    private final SpringDataAlbumRepository springDataAlbumRepository;
    private final AlbumMapper mapper;
    private final EntityManager entityManager;

    public AlbumPersistenceAdapter(SpringDataAlbumRepository springDataAlbumRepository, AlbumMapper mapper, EntityManager entityManager) {
        this.springDataAlbumRepository = springDataAlbumRepository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    public Album save(Album album) {
        AlbumEntity entity = mapper.toEntity(album);

        if (album.getCultoId() != null) {
            entity.setCulto(entityManager.getReference(CultoEntity.class, album.getCultoId()));
        }

        if (album.getEventId() != null) {
            entity.setEvent(entityManager.getReference(EventEntity.class, album.getEventId()));
        }

        return mapper.toDomain(springDataAlbumRepository.save(entity));
    }

    @Override
    public Page<Album> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<AlbumEntity> entities = springDataAlbumRepository.findAll(pageable);
        return entities.map(mapper::toDomain);
    }

    @Override
    public Optional<Album> findById(UUID id) {
        Optional<AlbumEntity> entity = springDataAlbumRepository.findById(id);
        return entity.map(mapper::toDomain);
    }

    @Override
    public Optional<Album> findByCultoId(UUID cultoId) {
        Optional<AlbumEntity> entity = springDataAlbumRepository.findByCulto_Id(cultoId);
        return entity.map(mapper::toDomain);
    }

    @Override
    public Optional<Album> findByEventId(UUID eventId) {
        Optional<AlbumEntity> entity = springDataAlbumRepository.findByEvent_Id(eventId);
        return entity.map(mapper::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return springDataAlbumRepository.existsById(id);
    }

    @Override
    public void deleteById(UUID id) {
        springDataAlbumRepository.deleteById(id);
    }
}
