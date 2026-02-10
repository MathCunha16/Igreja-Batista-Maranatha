package br.com.maranatha.application.port.in.ministry;

import br.com.maranatha.domain.model.Ministry;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface GetAllByUserIdUseCase {
    Page<Ministry> execute(UUID userId, int page, int size);
}
