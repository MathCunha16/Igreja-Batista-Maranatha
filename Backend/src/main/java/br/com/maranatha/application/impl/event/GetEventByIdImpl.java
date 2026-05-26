package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.GetSpecificEventOutput;
import br.com.maranatha.application.port.in.event.GetEventByIdUseCase;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.domain.model.Album;
import br.com.maranatha.domain.model.Event;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetEventByIdImpl implements GetEventByIdUseCase {

    private final EventRepositoryPort eventRepositoryPort;
    private final AlbumRepositoryPort albumRepository;

    public GetEventByIdImpl(EventRepositoryPort eventRepositoryPort, AlbumRepositoryPort albumRepository) {
        this.eventRepositoryPort = eventRepositoryPort;
        this.albumRepository = albumRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public GetSpecificEventOutput execute(UUID id) {
        Event event = eventRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));

        Album album = albumRepository.findByEventId(id)
                .orElse(null);

        if(album != null){
            return new GetSpecificEventOutput(event, album.getId());
        }

        return new GetSpecificEventOutput(event, null);
    }
}
