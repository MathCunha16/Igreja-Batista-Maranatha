package br.com.maranatha.application.port.in.album.photo;

import br.com.maranatha.domain.model.Photo;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface GetAllPhotosByAlbumUseCase {
    Page<Photo> execute(UUID albumId, int page, int size);
}
