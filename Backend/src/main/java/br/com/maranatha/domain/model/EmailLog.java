package br.com.maranatha.domain.model;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.domain.model.base.BaseEntity;
import br.com.maranatha.domain.model.enums.EmailEventType;
import br.com.maranatha.domain.model.enums.EmailStatus;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class EmailLog extends BaseEntity {

    private UUID id;
    private String recipient;
    private String subject;
    private EmailEventType eventType;
    private String templateName;
    private Map<String, Object> templateVariables;
    private EmailStatus status;
    private int attempts;
    private String errorMessage;

    public EmailLog() {
        // Empty constructor
    }

    public EmailLog(UUID id, String recipient, String subject, EmailEventType eventType, String templateName, Map<String, Object> templateVariables, EmailStatus status, int attempts, String errorMessage) {
        this.id = id;
        this.recipient = recipient;
        this.subject = subject;
        this.eventType = eventType;
        this.templateName = templateName;
        this.templateVariables = templateVariables;
        this.status = status;
        this.attempts = attempts;
        this.errorMessage = errorMessage;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public EmailEventType getEventType() {
        return eventType;
    }

    public void setEventType(EmailEventType eventType) {
        this.eventType = eventType;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public Map<String, Object> getTemplateVariables() {
        return templateVariables;
    }

    public void setTemplateVariables(Map<String, Object> templateVariables) {
        this.templateVariables = templateVariables;
    }

    public EmailStatus getStatus() {
        return status;
    }

    public void setStatus(EmailStatus status) {
        this.status = status;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void changeStatusTo(EmailStatus newStatus) {
        if (newStatus == null) throw new BusinessRuleException("Status cannot be null");
        if (this.status == newStatus) return;

        if (this.status != null && !this.status.canTransitionTo(newStatus)) {
            throw new BusinessRuleException("Cannot change status from " + this.status + " to " + newStatus);
        }

        this.status = newStatus;
    }

    public void incrementAttempts() {
        this.attempts++;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        EmailLog emailLog = (EmailLog) o;
        return Objects.equals(id, emailLog.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
