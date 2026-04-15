package br.com.maranatha.adapter.in.web.event.registration.dto;

import br.com.maranatha.domain.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record RegistrationViewResponse(
        UUID id,
        UUID eventId,
        UUID ticketId,
        UUID userId,
        BigDecimal pricePaid,
        PaymentStatus status,
        LocalDateTime checkInTime,
        LocalDateTime createdAt,
        boolean isPaid,
        boolean isCanceled,
        boolean isCheckedIn
) {
}
