package br.com.maranatha.adapter.out.persistence.event.ticket;

import br.com.maranatha.adapter.out.persistence.base.BaseJpaEntity;
import br.com.maranatha.adapter.out.persistence.event.EventEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "event_tickets")
public class EventTicketEntity extends BaseJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private EventEntity event;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO; // Zero by default

    @Column(name = "quantity_total" ,nullable = false)
    private int quantityTotal;

    @Column(name = "quantity_sold")
    private int quantitySold = 0;

    @Column(name = "requires_access_code", nullable = false)
    private boolean requiresAccessCode = false;

    @Column(name = "access_code")
    private String accessCode;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public EventTicketEntity() {
        // Empty constructor
    }

    public EventTicketEntity(UUID id, EventEntity event, String title, String description, BigDecimal price, int quantityTotal, int quantitySold, boolean requiresAccessCode, String accessCode, boolean active) {
        this.id = id;
        this.event = event;
        this.title = title;
        this.description = description;
        this.price = price;
        this.quantityTotal = quantityTotal;
        this.quantitySold = quantitySold;
        this.requiresAccessCode = requiresAccessCode;
        this.accessCode = accessCode;
        this.active = active;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getQuantityTotal() {
        return quantityTotal;
    }

    public void setQuantityTotal(int quantityTotal) {
        this.quantityTotal = quantityTotal;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public void setQuantitySold(int quantitySold) {
        this.quantitySold = quantitySold;
    }

    public boolean isRequiresAccessCode() {
        return requiresAccessCode;
    }

    public void setRequiresAccessCode(boolean requiresAccessCode) {
        this.requiresAccessCode = requiresAccessCode;
    }

    public String getAccessCode() {
        return accessCode;
    }

    public void setAccessCode(String accessCode) {
        this.accessCode = accessCode;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        EventTicketEntity that = (EventTicketEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
