package br.com.maranatha.domain.model;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.domain.model.base.BaseEntity;
import br.com.maranatha.domain.model.enums.BillingMethod;
import br.com.maranatha.domain.model.enums.BillingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Billing extends BaseEntity {

    private UUID id;
    private UUID registrationId;
    private String externalTransactionId;
    private BillingMethod billingMethod;
    private String paymentReceiptUrl;
    private BigDecimal amount;
    private BillingStatus status;
    private LocalDate dueDate;
    private LocalDateTime paidAt;

    public Billing() {
        // Empty constructor
    }

    public Billing(UUID id, UUID registrationId, String externalTransactionId, BillingMethod billingMethod, String paymentReceiptUrl, BigDecimal amount, BillingStatus status, LocalDate dueDate, LocalDateTime paidAt) {
        this.id = id;
        this.registrationId = registrationId;
        this.externalTransactionId = externalTransactionId;
        this.billingMethod = billingMethod;
        this.paymentReceiptUrl = paymentReceiptUrl;
        this.amount = amount;
        this.status = status;
        this.dueDate = dueDate;
        this.paidAt = paidAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(UUID registrationId) {
        this.registrationId = registrationId;
    }

    public String getExternalTransactionId() {
        return externalTransactionId;
    }

    public void setExternalTransactionId(String externalTransactionId) {
        this.externalTransactionId = externalTransactionId;
    }

    public BillingMethod getBillingMethod() {
        return billingMethod;
    }

    public void setBillingMethod(BillingMethod billingMethod) {
        this.billingMethod = billingMethod;
    }

    public String getPaymentReceiptUrl() {
        return paymentReceiptUrl;
    }

    public void setPaymentReceiptUrl(String paymentReceiptUrl) {
        this.paymentReceiptUrl = paymentReceiptUrl;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BillingStatus getStatus() {
        return status;
    }

    public void setStatus(BillingStatus status) {
        this.status = status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Billing billing = (Billing) o;
        return Objects.equals(id, billing.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
