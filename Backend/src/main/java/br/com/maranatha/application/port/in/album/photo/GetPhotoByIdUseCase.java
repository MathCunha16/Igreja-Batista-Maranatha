package br.com.maranatha.application.port.in.album.photo;

import br.com.maranatha.domain.model.Photo;

import java.util.UUID;

public interface GetPhotoByIdUseCase {
    Photo execute(UUID id);
}
