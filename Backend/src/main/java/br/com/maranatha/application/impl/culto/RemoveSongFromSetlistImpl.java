package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.RemoveSongFromSetlistUseCase;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.domain.model.Culto;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class RemoveSongFromSetlistImpl implements RemoveSongFromSetlistUseCase {

    private final CultoRepositoryPort cultoRepositoryPort;

    public RemoveSongFromSetlistImpl(CultoRepositoryPort cultoRepositoryPort) {
        this.cultoRepositoryPort = cultoRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(UUID cultoId, UUID songId) {
        Culto culto = cultoRepositoryPort.findById(cultoId)
                .orElseThrow(() -> new ResourceNotFoundException("Culto", cultoId));

        culto.removeSong(songId);

        cultoRepositoryPort.save(culto);
    }
}
