package br.com.maranatha.application.impl.song;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.song.GetSongByIdUseCase;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Song;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetSongByIdImpl implements GetSongByIdUseCase {

    private final SongRepositoryPort songRepositoryPort;

    public GetSongByIdImpl(SongRepositoryPort songRepositoryPort) {
        this.songRepositoryPort = songRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Song execute(UUID id) {
        return songRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Song", id));
    }
}
