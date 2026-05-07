package br.com.maranatha.application.port.in.event.registration;

import org.springframework.data.domain.Page;

import java.util.UUID;

public interface GetAllByEventUseCase {
    Page<RegistrationWithUserDetails> execute(UUID eventId, int page, int size);
}
