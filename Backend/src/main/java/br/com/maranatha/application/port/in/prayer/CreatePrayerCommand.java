package br.com.maranatha.application.port.in.prayer;

import java.util.UUID;

public record CreatePrayerCommand(
        String text,
        boolean isAnonymous,
        boolean isPrivate,
        String authorName,
        UUID loggedUserId
) {}
