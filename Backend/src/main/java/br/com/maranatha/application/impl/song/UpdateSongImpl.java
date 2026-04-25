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

        String effectiveTitle = command.title() != null ? command.title() : song.getTitle();
        String effectiveArtist = command.artist() != null ? command.artist() : song.getArtist();

        boolean titleChanged = command.title() != null && !command.title().equalsIgnoreCase(song.getTitle());
        boolean artistChanged = command.artist() != null
                && (song.getArtist() == null || !command.artist().equalsIgnoreCase(song.getArtist()));

        if (titleChanged || artistChanged) {
            if (songRepositoryPort.existsByTitleAndArtist(effectiveTitle, effectiveArtist)) {
                throw new ResourceAlreadyExistsException("Song", "title and artist", effectiveTitle + " - " + effectiveArtist);
            }
        }

        if (command.title() != null) song.setTitle(command.title());
        if (command.artist() != null) song.setArtist(command.artist());
        song.setUpdatedAt(LocalDateTime.now());

        return songRepositoryPort.save(song);
    }
}
