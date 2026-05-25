package br.com.maranatha.infrastructure.configuration.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@Validated
@ConfigurationProperties(prefix = "maranatha.security")
public class SecurityProperties {

    @NotBlank(message = "The qrCodeSecret must be provided in application.yml")
    private String qrCodeSecret;

    @NotBlank(message = "The jwtRecoverySecret must be provided in application.yml")
    private String jwtRecoverySecret;

    @NotBlank(message = "The frontendUrl must be provided in application.yml")
    private String frontendUrl;

    public String getQrCodeSecret() {
        return qrCodeSecret;
    }

    public void setQrCodeSecret(String qrCodeSecret) {
        this.qrCodeSecret = qrCodeSecret;
    }

    public String getJwtRecoverySecret() {
        return jwtRecoverySecret;
    }

    public void setJwtRecoverySecret(String jwtRecoverySecret) {
        this.jwtRecoverySecret = jwtRecoverySecret;
    }

    public String getFrontendUrl() {
        return frontendUrl;
    }

    public void setFrontendUrl(String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }
}
