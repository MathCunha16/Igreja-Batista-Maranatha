package br.com.maranatha.application.port.in.culto;

import java.util.UUID;

public interface RemoveSongFromSetlistUseCase {
    void execute(UUID cultoId, UUID songId);
}
