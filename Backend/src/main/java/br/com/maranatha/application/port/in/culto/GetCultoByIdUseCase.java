package br.com.maranatha.application.port.in.culto;

import java.util.UUID;

public interface GetCultoByIdUseCase {
    GetCultoByIdOutput execute(UUID id);
}
