package br.com.maranatha.application.port.in.album;

import br.com.maranatha.domain.model.Album;

import java.util.UUID;

public interface GetAlbumByIdUseCase {
    Album execute(UUID id);
}
