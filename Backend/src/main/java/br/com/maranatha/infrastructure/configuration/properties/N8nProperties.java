package br.com.maranatha.infrastructure.configuration.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@Validated
@ConfigurationProperties(prefix = "app.n8n")
public class N8nProperties {

    @NotBlank(message = "The webhook url must be provided in application.yml")
    private String webhookUrl;

    private String n8nPhotoExtractorSecret;

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public String getN8nPhotoExtractorSecret() {
        return n8nPhotoExtractorSecret;
    }

    public void setN8nPhotoExtractorSecret(String n8nPhotoExtractorSecret) {
        this.n8nPhotoExtractorSecret = n8nPhotoExtractorSecret;
    }
}
