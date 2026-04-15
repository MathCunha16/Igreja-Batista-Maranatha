package br.com.maranatha.domain.model;

import br.com.maranatha.domain.model.base.BaseEntity;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class EventTicket extends BaseEntity {

    private UUID id;
    private UUID eventId;
    private String title;
    private String description;
    private BigDecimal price;
    private int quantityTotal;
    private int quantitySold;
    private boolean requiresAccessCode;
    private String accessCode;
    private boolean active;

    public EventTicket() {
        // Empty constructor
    }

    public EventTicket(UUID id, UUID eventId, String title, String description, BigDecimal price, int quantityTotal, int quantitySold, boolean requiresAccessCode, String accessCode, boolean active) {
        this.id = id;
        this.eventId = eventId;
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

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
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

    public void restoreTicket() {
        if (this.quantitySold > 0) {
            this.quantitySold--;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        EventTicket that = (EventTicket) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
