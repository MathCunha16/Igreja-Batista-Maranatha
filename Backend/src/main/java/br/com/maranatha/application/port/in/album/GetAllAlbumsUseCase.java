package br.com.maranatha.application.port.in.album;

import br.com.maranatha.domain.model.Album;
import org.springframework.data.domain.Page;

public interface GetAllAlbumsUseCase {
    Page<Album> execute(int page, int size);
}
