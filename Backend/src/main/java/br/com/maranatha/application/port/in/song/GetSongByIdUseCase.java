package br.com.maranatha.application.port.in.song;

import br.com.maranatha.domain.model.Song;
import java.util.UUID;

public interface GetSongByIdUseCase {
    Song execute(UUID id);
}
