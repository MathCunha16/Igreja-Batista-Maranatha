package br.com.maranatha.application.port.in.album;

import br.com.maranatha.domain.model.Album;

public interface CreateAlbumUseCase {
    Album execute(CreateAlbumCommand command);
}
