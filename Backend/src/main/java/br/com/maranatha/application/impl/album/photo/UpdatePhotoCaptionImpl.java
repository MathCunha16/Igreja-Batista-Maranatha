package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.photo.UpdatePhotoCaptionUseCase;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.domain.model.Photo;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class UpdatePhotoCaptionImpl implements UpdatePhotoCaptionUseCase {

    private final PhotoRepositoryPort photoRepositoryPort;

    public UpdatePhotoCaptionImpl(PhotoRepositoryPort photoRepositoryPort) {
        this.photoRepositoryPort = photoRepositoryPort;
    }

    @Override
    @Transactional
    public Photo execute(UUID photoId, String caption) {

        Photo photo = photoRepositoryPort.findById(photoId)
                .orElseThrow(() -> new ResourceNotFoundException("Photo", photoId));

        photo.setCaption(caption);

        return photoRepositoryPort.save(photo);

    }
}
