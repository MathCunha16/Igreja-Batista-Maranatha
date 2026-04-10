package br.com.maranatha.application.port.in.song;

import br.com.maranatha.domain.model.Song;

public interface CreateSongUseCase {
    Song execute(CreateSongCommand command);
}
