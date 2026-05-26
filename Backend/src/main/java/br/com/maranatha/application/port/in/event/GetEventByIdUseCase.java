package br.com.maranatha.application.port.in.event;

import java.util.UUID;

public interface GetEventByIdUseCase {
    GetSpecificEventOutput execute(UUID id);
}
