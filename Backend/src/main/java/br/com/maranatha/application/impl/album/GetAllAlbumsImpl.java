package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.port.in.album.GetAllAlbumsUseCase;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.domain.model.Album;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class GetAllAlbumsImpl implements GetAllAlbumsUseCase {

    private final AlbumRepositoryPort albumRepositoryPort;

    public GetAllAlbumsImpl(AlbumRepositoryPort albumRepositoryPort) {
        this.albumRepositoryPort = albumRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Album> execute(int page, int size) {
        return albumRepositoryPort.findAll(page, size);
    }
}
