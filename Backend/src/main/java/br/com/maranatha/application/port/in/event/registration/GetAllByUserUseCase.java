package br.com.maranatha.application.port.in.event.registration;

import br.com.maranatha.domain.model.Registration;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface GetAllByUserUseCase{
    Page<Registration> execute(UUID userId, int page, int size);
}
