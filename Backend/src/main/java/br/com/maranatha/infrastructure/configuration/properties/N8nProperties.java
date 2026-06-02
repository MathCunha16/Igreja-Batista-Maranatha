package br.com.maranatha.infrastructure.configuration.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@Validated
@ConfigurationProperties(prefix = "app.n8n")
public class N8nProperties {

    @NotBlank(message = "The n8n webhook url must be provided in application.yml")
    private String n8nWebhookUrl;

    private String n8nPhotoExtractorSecret;

    public String getN8nWebhookUrl() {
        return n8nWebhookUrl;
    }

    public void setN8nWebhookUrl(String webhookUrl) {
        this.n8nWebhookUrl = webhookUrl;
    }

    public String getN8nPhotoExtractorSecret() {
        return n8nPhotoExtractorSecret;
    }

    public void setN8nPhotoExtractorSecret(String n8nPhotoExtractorSecret) {
        this.n8nPhotoExtractorSecret = n8nPhotoExtractorSecret;
    }
}
