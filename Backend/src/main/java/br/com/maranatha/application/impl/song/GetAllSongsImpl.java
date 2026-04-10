package br.com.maranatha.application.impl.song;

import br.com.maranatha.application.port.in.song.GetAllSongsUseCase;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Song;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class GetAllSongsImpl implements GetAllSongsUseCase {

    private final SongRepositoryPort songRepositoryPort;

    public GetAllSongsImpl(SongRepositoryPort songRepositoryPort) {
        this.songRepositoryPort = songRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Song> execute(int page, int size) {
        return songRepositoryPort.findAll(page, size);
    }
}
