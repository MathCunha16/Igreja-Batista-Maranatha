package br.com.maranatha.application.port.in.song;

import java.util.UUID;

public interface DeleteSongUseCase {
    void execute(UUID id);
}
