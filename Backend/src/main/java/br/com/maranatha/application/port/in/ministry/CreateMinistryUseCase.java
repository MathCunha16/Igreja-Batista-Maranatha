package br.com.maranatha.application.port.in.ministry;

import br.com.maranatha.domain.model.Ministry;

public interface CreateMinistryUseCase {
    Ministry execute(CreateMinistryCommand command);
}
