package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.GetAlbumByIdUseCase;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.domain.model.Album;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetAlbumByIdImpl implements GetAlbumByIdUseCase {

    private final AlbumRepositoryPort albumRepositoryPort;

    public GetAlbumByIdImpl(AlbumRepositoryPort albumRepositoryPort) {
        this.albumRepositoryPort = albumRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Album execute(UUID id) {
        return albumRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Album", id));
    }
}
