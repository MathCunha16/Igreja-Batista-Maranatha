package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.GetEventBySlugUseCase;
import br.com.maranatha.application.port.in.event.GetSpecificEventOutput;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.domain.model.Album;
import br.com.maranatha.domain.model.Event;
import org.springframework.transaction.annotation.Transactional;

public class GetEventBySlugImpl implements GetEventBySlugUseCase {

    private final EventRepositoryPort eventRepositoryPort;
    private final AlbumRepositoryPort albumRepository;

    public GetEventBySlugImpl(EventRepositoryPort eventRepositoryPort, AlbumRepositoryPort albumRepository) {
        this.eventRepositoryPort = eventRepositoryPort;
        this.albumRepository = albumRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public GetSpecificEventOutput execute(String slug) {
        Event event = eventRepositoryPort.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Event", slug));

        Album album = albumRepository.findByEventId(event.getId())
                .orElse(null);

        if (album != null){
            return new GetSpecificEventOutput(event, album.getId());
        }

        return new GetSpecificEventOutput(event, null);
    }
}