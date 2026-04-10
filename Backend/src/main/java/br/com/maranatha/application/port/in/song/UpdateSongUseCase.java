package br.com.maranatha.application.port.in.song;

import br.com.maranatha.domain.model.Song;

public interface UpdateSongUseCase {
    Song execute(UpdateSongCommand command);
}
