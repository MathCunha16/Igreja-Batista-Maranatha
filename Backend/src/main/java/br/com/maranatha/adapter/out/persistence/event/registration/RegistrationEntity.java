package br.com.maranatha.adapter.out.persistence.event.registration;

import br.com.maranatha.adapter.out.persistence.base.BaseJpaEntity;
import br.com.maranatha.adapter.out.persistence.event.EventEntity;
import br.com.maranatha.adapter.out.persistence.event.ticket.EventTicketEntity;
import br.com.maranatha.adapter.out.persistence.user.UserEntity;
import br.com.maranatha.domain.model.enums.BillingStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnTransformer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "registrations",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_registrations_user_event", columnNames = {"user_id", "event_id"})
        }
)
public class RegistrationEntity extends BaseJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private EventEntity event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private EventTicketEntity ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "price_paid", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePaid;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @ColumnTransformer(write = "?::billing_status")
    private BillingStatus status;

    @Column(name = "check_in_time")
    private LocalDateTime checkInTime;

    public RegistrationEntity() {
        // Empty constructor
    }

    public RegistrationEntity(UUID id, EventEntity event, EventTicketEntity ticket, UserEntity user, BigDecimal pricePaid, BillingStatus status, LocalDateTime checkInTime) {
        this.id = id;
        this.event = event;
        this.ticket = ticket;
        this.user = user;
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

    public EventEntity getEvent() {
        return event;
    }

    public void setEvent(EventEntity event) {
        this.event = event;
    }

    public EventTicketEntity getTicket() {
        return ticket;
    }

    public void setTicket(EventTicketEntity ticket) {
        this.ticket = ticket;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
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

    public void setStatus(BillingStatus status) {
        this.status = status;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RegistrationEntity that = (RegistrationEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
