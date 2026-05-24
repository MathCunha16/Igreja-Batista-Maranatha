package br.com.maranatha.domain.model.enums;

public enum EmailEventType {

    WELCOME_REGISTRATION("email/welcome-template", "Bem-vindo à Igreja Batista Maranatha!"),
    PASSWORD_RECOVERY("email/password-recovery", "Instruções para redefinir sua senha"),
    TICKET_ISSUED("email/event-ticket", "Seu ingresso chegou!");

    private final String templateName;
    private final String defaultSubject;

    EmailEventType(String templateName, String defaultSubject) {
        this.templateName = templateName;
        this.defaultSubject = defaultSubject;
    }

    public String getTemplateName() {
        return templateName;
    }

    public String getDefaultSubject() {
        return defaultSubject;
    }
}