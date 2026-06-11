package br.com.maranatha.domain.model;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.domain.model.base.BaseEntity;
import br.com.maranatha.domain.model.enums.BillingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Registration extends BaseEntity {

    private UUID id;
    private UUID eventId;
    private UUID ticketId;
    private UUID userId;
    private BigDecimal pricePaid;
    private BillingStatus status;
    private LocalDateTime checkInTime;

    public Registration() {
        // Empty constructor
    }

    public Registration(UUID id, UUID eventId, UUID ticketId, UUID userId, BigDecimal pricePaid, BillingStatus status, LocalDateTime checkInTime) {
        this.id = id;
        this.eventId = eventId;
        this.ticketId = ticketId;
        this.userId = userId;
        this.pricePaid = pricePaid;
        this.status = status;
        this.checkInTime = checkInTime;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public UUID getTicketId() {
        return ticketId;
    }

    public void setTicketId(UUID ticketId) {
        this.ticketId = ticketId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public BigDecimal getPricePaid() {
        return pricePaid;
    }

    public void setPricePaid(BigDecimal pricePaid) {
        this.pricePaid = pricePaid;
    }

    public BillingStatus getStatus() {
        return status;
    }

    public void setStatus(BillingStatus status) { // DO NOT USE THIS METHOD. It's here only for mapper
        this.status = status;
    }

    public void changeStatusTo(BillingStatus newStatus) {
        if (newStatus == null) throw new BusinessRuleException("Status cannot be null");

        if (this.status == newStatus) return;

        if (this.status != null) {
            if (!this.status.canTransitionTo(newStatus)) {
                throw new BusinessRuleException("Cannot change status from " + this.status + " to " + newStatus);
            }
        } else {
            if (newStatus != BillingStatus.PENDING) {
                throw new BusinessRuleException("New registration must start with PENDING status");
            }
        }

        this.status = newStatus;
        this.setUpdatedAt(LocalDateTime.now());
    }

    public void cancelFreeRegistration() {

        if (this.pricePaid == null || this.pricePaid.compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessRuleException("Only free registrations can be canceled (pricePaid=" + this.pricePaid + ")");
        }

        if (this.status != BillingStatus.PAID) {
            throw new BusinessRuleException("Cannot cancel free registration with status: " + this.status);
        }
        this.status = BillingStatus.CANCELED;
        this.setUpdatedAt(LocalDateTime.now());
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public void performCheckIn() {
        if (this.status != BillingStatus.PAID) {
            throw new BusinessRuleException("Registration must be paid to check in");
        }
        if (this.checkInTime != null) {
            throw new BusinessRuleException("Registration already checked in at " + this.checkInTime);
        }

        this.checkInTime = LocalDateTime.now();
        this.setUpdatedAt(LocalDateTime.now());
    }

    public boolean hasCheckedIn() {
        return this.checkInTime != null;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Registration that = (Registration) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
