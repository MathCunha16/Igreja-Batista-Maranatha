package br.com.maranatha.application.port.in.prayer;

import br.com.maranatha.domain.model.PrayerRequest;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface ListUserRequestsUseCase {
    Page<PrayerRequest> execute(UUID userId, int page, int size);
}
