package br.com.maranatha.application.port.in.prayer;

import java.util.UUID;

public interface DeletePrayerUseCase {
    void execute(UUID prayerRequestId, UUID loggedUserId, boolean isAdmin);
}
