package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.AddSongToSetlistCommand;
import br.com.maranatha.application.port.in.culto.AddSongToSetlistUseCase;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Culto;
import org.springframework.transaction.annotation.Transactional;

public class AddSongToSetlistImpl implements AddSongToSetlistUseCase {

    private final CultoRepositoryPort cultoRepositoryPort;
    private final SongRepositoryPort songRepositoryPort;

    public AddSongToSetlistImpl(CultoRepositoryPort cultoRepositoryPort, SongRepositoryPort songRepositoryPort) {
        this.cultoRepositoryPort = cultoRepositoryPort;
        this.songRepositoryPort = songRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(AddSongToSetlistCommand command) {
        Culto culto = cultoRepositoryPort.findById(command.cultoId())
                .orElseThrow(() -> new ResourceNotFoundException("Culto", command.cultoId()));

        if (!songRepositoryPort.existsById(command.songId())) {
            throw new ResourceNotFoundException("Song", command.songId());
        }

        culto.addSong(command.songId(), command.position());

        cultoRepositoryPort.save(culto);
    }
}
