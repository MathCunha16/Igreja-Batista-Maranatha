package br.com.maranatha.application.port.in.event;

import java.util.UUID;

public interface DeleteEventUseCase {
    void execute(UUID id);
}
