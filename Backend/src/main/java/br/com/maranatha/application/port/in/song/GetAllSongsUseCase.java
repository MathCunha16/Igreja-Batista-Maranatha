package br.com.maranatha.application.port.in.song;

import br.com.maranatha.domain.model.Song;
import org.springframework.data.domain.Page;

public interface GetAllSongsUseCase {
    Page<Song> execute(int page, int size);
}
