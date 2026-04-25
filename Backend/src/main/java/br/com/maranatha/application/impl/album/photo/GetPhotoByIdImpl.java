package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.photo.GetPhotoByIdUseCase;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.domain.model.Photo;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetPhotoByIdImpl implements GetPhotoByIdUseCase {

    private final PhotoRepositoryPort photoRepositoryPort;

    public GetPhotoByIdImpl(PhotoRepositoryPort photoRepositoryPort) {
        this.photoRepositoryPort = photoRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Photo execute(UUID id) {
        return photoRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Photo", id));
    }
}
