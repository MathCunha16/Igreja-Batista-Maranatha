package br.com.maranatha.application.port.in.prayer;

import br.com.maranatha.domain.model.PrayerRequest;
import org.springframework.data.domain.Page;

public interface ListAllRequestsUseCase {
    Page<PrayerRequest> execute(int page, int size);
}
