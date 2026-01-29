package br.com.maranatha.application.port.in.prayer;

import br.com.maranatha.domain.model.enums.PrayerStatus;

import java.util.UUID;

public record UpdatePrayerStatusCommand(
        UUID id,
        PrayerStatus status,
        boolean isAdmin
) {
}
