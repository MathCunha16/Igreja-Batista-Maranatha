package br.com.maranatha.application.port.in.culto;

import br.com.maranatha.domain.model.Culto;
import org.springframework.data.domain.Page;

public interface GetAllCultosUseCase {
    Page<Culto> execute(int page, int size);
}
