package br.com.maranatha.application.impl.song;

import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.port.in.song.CreateSongCommand;
import br.com.maranatha.application.port.in.song.CreateSongUseCase;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Song;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreateSongImpl implements CreateSongUseCase {

    private final SongRepositoryPort songRepositoryPort;

    public CreateSongImpl(SongRepositoryPort songRepositoryPort) {
        this.songRepositoryPort = songRepositoryPort;
    }

    @Override
    @Transactional
    public Song execute(CreateSongCommand command) {
        if (songRepositoryPort.existsByTitleAndArtist(command.title(), command.artist())) {
            throw new ResourceAlreadyExistsException("Song", "title and artist", command.title() + " - " + command.artist());
        }

        Song song = new Song();
        song.setId(UUID.randomUUID());
        song.setTitle(command.title());
        song.setArtist(command.artist());
        song.setCreatedAt(LocalDateTime.now());

        return songRepositoryPort.save(song);
    }
}
