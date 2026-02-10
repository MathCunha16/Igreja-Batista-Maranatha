package br.com.maranatha.application.port.in.ministry;

import br.com.maranatha.domain.model.Ministry;
import org.springframework.data.domain.Page;

public interface GetAllMinistriesUseCase {
    Page<Ministry> execute(int page, int size);
}
