package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.port.in.album.photo.GetAllPhotosByAlbumUseCase;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.domain.model.Photo;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetAllPhotosByAlbumImpl implements GetAllPhotosByAlbumUseCase {

    private final PhotoRepositoryPort photoRepositoryPort;

    public GetAllPhotosByAlbumImpl(PhotoRepositoryPort photoRepositoryPort) {
        this.photoRepositoryPort = photoRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Photo> execute(UUID albumId, int page, int size) {
        return photoRepositoryPort.findAllByAlbumId(albumId, page, size);
    }
}
