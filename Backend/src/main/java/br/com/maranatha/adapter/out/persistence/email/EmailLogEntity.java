package br.com.maranatha.adapter.out.persistence.email;

import br.com.maranatha.adapter.out.persistence.base.BaseJpaEntity;
import br.com.maranatha.domain.model.enums.EmailEventType;
import br.com.maranatha.domain.model.enums.EmailStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Table(name = "email_logs")
@Entity
public class EmailLogEntity extends BaseJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String recipient;

    @Column(nullable = false)
    private String subject;

    @Column(name = "event_type", nullable = false)
    private EmailEventType eventType;

    @Column(name = "template_name", nullable = false)
    private String templateName;

    @Column(name = "template_variables")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> templateVariables;

    @Column(nullable = false)
    private EmailStatus status;

    @Column(nullable = false)
    private int attempts = 0;

    @Column(name = "error_message")
    private String errorMessage;

    public EmailLogEntity() {
        // Empty constructor
    }

    public EmailLogEntity(UUID id, String recipient, String subject, EmailEventType eventType, String templateName, Map<String, Object> templateVariables, EmailStatus status, int attempts, String errorMessage) {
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        EmailLogEntity that = (EmailLogEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
