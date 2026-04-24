package br.com.maranatha.application.port.in.album;

import br.com.maranatha.domain.model.Album;

import java.util.UUID;

public interface UpdateAlbumUseCase {
    Album execute (UUID id, CreateAlbumCommand command);
}
