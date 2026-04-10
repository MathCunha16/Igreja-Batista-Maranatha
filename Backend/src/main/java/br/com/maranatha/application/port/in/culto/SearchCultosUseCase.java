package br.com.maranatha.application.port.in.culto;

import br.com.maranatha.domain.model.Culto;
import org.springframework.data.domain.Page;

public interface SearchCultosUseCase {
    Page<Culto> execute(SearchCultosQuery query);
}
