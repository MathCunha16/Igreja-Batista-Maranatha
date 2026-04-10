package br.com.maranatha.application.port.in.culto;

import br.com.maranatha.domain.model.Culto;

public interface UpdateCultoUseCase {
    Culto execute(UpdateCultoCommand command);
}
