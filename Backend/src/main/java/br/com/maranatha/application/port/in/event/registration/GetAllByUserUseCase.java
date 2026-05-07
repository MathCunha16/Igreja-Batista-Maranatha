package br.com.maranatha.application.port.in.event.registration;

import org.springframework.data.domain.Page;

import java.util.UUID;

public interface GetAllByUserUseCase{
    Page<RegistrationWithBilling> execute(UUID userId, int page, int size);
}
