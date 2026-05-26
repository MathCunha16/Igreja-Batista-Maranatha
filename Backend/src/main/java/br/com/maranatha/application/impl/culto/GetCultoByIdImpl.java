package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.GetCultoByIdOutput;
import br.com.maranatha.application.port.in.culto.GetCultoByIdUseCase;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.domain.model.Album;
import br.com.maranatha.domain.model.Culto;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetCultoByIdImpl implements GetCultoByIdUseCase {

    private final CultoRepositoryPort cultoRepositoryPort;
    private final AlbumRepositoryPort albumRepository;

    public GetCultoByIdImpl(CultoRepositoryPort cultoRepositoryPort, AlbumRepositoryPort albumRepository) {
        this.cultoRepositoryPort = cultoRepositoryPort;
        this.albumRepository = albumRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public GetCultoByIdOutput execute(UUID id) {

        Culto culto = cultoRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Culto", id));

        Album album = albumRepository.findByCultoId(id)
                .orElse(null);

        if (album != null) {
            UUID linkedAlbumId = album.getId();
            return new GetCultoByIdOutput(culto, linkedAlbumId);
        }

        return new GetCultoByIdOutput(culto, null);

    }
}
