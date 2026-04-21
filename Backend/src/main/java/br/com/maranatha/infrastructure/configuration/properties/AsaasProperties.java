package br.com.maranatha.infrastructure.configuration.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@Validated
@ConfigurationProperties(prefix = "asaas")
public class AsaasProperties {

    @NotBlank(message = "The api url must be provided in application.yml")
    private String apiUrl;
    @NotBlank(message = "The api key must be provided in application.yml")
    private String apiKey;
    @NotBlank(message = "The webhook url must be provided in application.yml")
    private String webhookUrl;
    @NotBlank(message = "The webhook token must be provided in application.yml")
    private String webhookSecret;


    public void setWebhookSecret(String webhookSecret) {
        this.webhookSecret = webhookSecret;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public String getWebhookSecret() {
        return webhookSecret;
    }
}
