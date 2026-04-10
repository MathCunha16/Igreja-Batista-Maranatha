package br.com.maranatha.application.impl.song;

import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.song.UpdateSongCommand;
import br.com.maranatha.application.port.in.song.UpdateSongUseCase;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Song;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class UpdateSongImpl implements UpdateSongUseCase {

    private final SongRepositoryPort songRepositoryPort;

    public UpdateSongImpl(SongRepositoryPort songRepositoryPort) {
        this.songRepositoryPort = songRepositoryPort;
    }

    @Override
    @Transactional
    public Song execute(UpdateSongCommand command) {
        Song song = songRepositoryPort.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("Song", command.id()));

        if (command.title() != null && command.artist() != null) {
            // Check if another song has same title and artist
            if (!song.getTitle().equalsIgnoreCase(command.title()) || !song.getArtist().equalsIgnoreCase(command.artist())) {
                if (songRepositoryPort.existsByTitleAndArtist(command.title(), command.artist())) {
                    throw new ResourceAlreadyExistsException("Song", "title and artist", command.title() + " - " + command.artist());
                }
            }
        }

        if (command.title() != null) song.setTitle(command.title());
        if (command.artist() != null) song.setArtist(command.artist());
        song.setUpdatedAt(LocalDateTime.now());

        return songRepositoryPort.save(song);
    }
}
