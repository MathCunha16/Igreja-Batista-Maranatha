package br.com.maranatha.application.port.in.album.photo;

import br.com.maranatha.domain.model.Photo;

import java.util.UUID;

public interface UpdatePhotoCaptionUseCase {
    Photo execute(UUID photoId, String caption);
}
