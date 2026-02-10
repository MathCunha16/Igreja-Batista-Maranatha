package br.com.maranatha.application.port.in.ministry;

import br.com.maranatha.domain.model.Ministry;

import java.util.UUID;

public interface GetMinistryByIdUseCase {
    Ministry execute(UUID id);
}
