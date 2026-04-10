package br.com.maranatha.application.impl.song;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.song.DeleteSongUseCase;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteSongImpl implements DeleteSongUseCase {

    private final SongRepositoryPort songRepositoryPort;

    public DeleteSongImpl(SongRepositoryPort songRepositoryPort) {
        this.songRepositoryPort = songRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(UUID id) {
        if (!songRepositoryPort.existsById(id)) {
            throw new ResourceNotFoundException("Song", id);
        }
        songRepositoryPort.deleteById(id);
    }
}
