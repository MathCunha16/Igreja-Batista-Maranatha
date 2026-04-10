package br.com.maranatha.application.port.in.culto;

import br.com.maranatha.domain.model.Culto;

public interface CreateCultoUseCase {
    Culto execute(CreateCultoCommand command);
}
