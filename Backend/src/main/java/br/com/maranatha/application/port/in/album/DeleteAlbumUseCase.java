package br.com.maranatha.application.port.in.album;

import java.util.UUID;

public interface DeleteAlbumUseCase {
    void execute(UUID id);
}
