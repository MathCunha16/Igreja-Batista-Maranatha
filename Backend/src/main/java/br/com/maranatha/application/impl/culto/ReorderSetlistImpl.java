package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.ReorderSetlistCommand;
import br.com.maranatha.application.port.in.culto.ReorderSetlistUseCase;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Culto;
import br.com.maranatha.domain.model.CultoSetlistItem;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class ReorderSetlistImpl implements ReorderSetlistUseCase {

    private final CultoRepositoryPort cultoRepositoryPort;
    private final SongRepositoryPort songRepositoryPort;

    public ReorderSetlistImpl(CultoRepositoryPort cultoRepositoryPort, SongRepositoryPort songRepositoryPort) {
        this.cultoRepositoryPort = cultoRepositoryPort;
        this.songRepositoryPort = songRepositoryPort;
    }

    @Override
    @Transactional
    public void execute(ReorderSetlistCommand command) {
        Culto culto = cultoRepositoryPort.findById(command.cultoId())
                .orElseThrow(() -> new ResourceNotFoundException("Culto", command.cultoId()));

        List<CultoSetlistItem> domainItems = command.setList().stream()
                .map(item -> {
                    if (!songRepositoryPort.existsById(item.songId())) {
                        throw new ResourceNotFoundException("Song", item.songId());
                    }
                    return new CultoSetlistItem(culto.getId(), item.songId(), item.position());
                })
                .toList();

        culto.updateSetlist(domainItems);

        cultoRepositoryPort.save(culto);
    }
}
