package br.com.maranatha.adapter.out.persistence.album.photo;

import br.com.maranatha.adapter.out.persistence.album.AlbumEntity;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.domain.model.Photo;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PhotoPersistenceAdapter implements PhotoRepositoryPort {


    private final SpringDataPhotoRepository springDataPhotoRepository;
    private final PhotoMapper mapper;
    private final EntityManager entityManager;

    public PhotoPersistenceAdapter(SpringDataPhotoRepository springDataPhotoRepository, PhotoMapper mapper, EntityManager entityManager) {
        this.springDataPhotoRepository = springDataPhotoRepository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    public Photo save(Photo photo) {
        PhotoEntity entity = mapper.toEntity(photo);

        if (photo.getAlbumId() != null) {
            entity.setAlbum(entityManager.getReference(AlbumEntity.class, photo.getAlbumId()));
        }

        PhotoEntity savedPhoto = springDataPhotoRepository.save(entity);
        return mapper.toDomain(savedPhoto);
    }

    @Override
    public Optional<Photo> findById(UUID id) {
        Optional<PhotoEntity> entity = springDataPhotoRepository.findById(id);
        return entity.map(mapper::toDomain);
    }

    @Override
    public Page<Photo> findAllByAlbumId(UUID albumId ,int page, int size) {
        Pageable pageable = PageRequest.of(page, size).withSort(Sort.by("createdAt").ascending());
        Page<PhotoEntity> entities = springDataPhotoRepository.findAllByAlbum_Id(albumId, pageable);
        return entities.map(mapper::toDomain);
    }

    @Override
    public List<Photo> findAllByAlbumId(UUID albumId) {
        List<PhotoEntity> photoEntitiesList = springDataPhotoRepository.findAllByAlbum_Id(albumId);
        return photoEntitiesList.stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsById(UUID id) {
        return springDataPhotoRepository.existsById(id);
    }

    @Override
    public void deleteById(UUID id) {
        springDataPhotoRepository.deleteById(id);
    }

    @Override
    public boolean existsByAlbumId(UUID albumId){return springDataPhotoRepository.existsByAlbum_Id(albumId);
    }
}
