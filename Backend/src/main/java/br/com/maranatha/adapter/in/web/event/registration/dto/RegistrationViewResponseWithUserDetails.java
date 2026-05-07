package br.com.maranatha.adapter.in.web.event.registration.dto;

import br.com.maranatha.domain.model.enums.BillingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record RegistrationViewResponseWithUserDetails(
        UUID id,
        UUID eventId,
        UUID ticketId,
        UUID userId,
        String fullName,
        String profileImageUrl,
        BigDecimal pricePaid,
        BillingStatus status,
        LocalDateTime checkInTime,
        LocalDateTime createdAt,
        UUID billingId
) {
}
