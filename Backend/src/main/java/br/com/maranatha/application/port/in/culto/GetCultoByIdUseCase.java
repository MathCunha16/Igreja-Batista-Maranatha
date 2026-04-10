package br.com.maranatha.application.port.in.culto;

import br.com.maranatha.domain.model.Culto;

import java.util.UUID;

public interface GetCultoByIdUseCase {
    Culto execute(UUID id);
}
