package br.com.maranatha.application.impl.song;

import br.com.maranatha.application.port.in.song.SearchSongsQuery;
import br.com.maranatha.application.port.in.song.SearchSongsUseCase;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Song;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class SearchSongsImpl implements SearchSongsUseCase {

    private final SongRepositoryPort songRepositoryPort;

    public SearchSongsImpl(SongRepositoryPort songRepositoryPort) {
        this.songRepositoryPort = songRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Song> execute(SearchSongsQuery query) {
        return songRepositoryPort.search(
                query.searchTerm(),
                query.page(),
                query.size()
        );
    }
}
