package br.com.maranatha.application.port.in.prayer;

import br.com.maranatha.domain.model.PrayerRequest;

public interface UpdatePrayerStatusUseCase {
    PrayerRequest execute(UpdatePrayerStatusCommand command);
}
