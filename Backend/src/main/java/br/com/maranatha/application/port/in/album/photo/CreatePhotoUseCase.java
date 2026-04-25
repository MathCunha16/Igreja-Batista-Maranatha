package br.com.maranatha.application.port.in.album.photo;

import br.com.maranatha.domain.model.Photo;

public interface CreatePhotoUseCase {
    Photo execute(CreatePhotoCommand command);
}
