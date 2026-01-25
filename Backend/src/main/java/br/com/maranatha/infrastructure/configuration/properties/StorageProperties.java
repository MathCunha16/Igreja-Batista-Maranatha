package br.com.maranatha.infrastructure.configuration.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@Validated
@ConfigurationProperties(prefix = "storage")
public class StorageProperties {

    @NotBlank(message = "The public url must be provided in application.yml")
    private String publicUrl;

    @NotBlank(message = "The bucket name must be provided in application.yml")
    private String bucketName;

    @NotBlank(message = "The default profile image key must be provided in application.yml")
    private String defaultProfileImageKey;

    public String getPublicUrl() {
        return publicUrl;
    }

    public void setPublicUrl(String publicUrl) {
        this.publicUrl = publicUrl;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getDefaultProfileImageKey() {
        return defaultProfileImageKey;
    }

    public void setDefaultProfileImageKey(String defaultProfileImageKey) {
        this.defaultProfileImageKey = defaultProfileImageKey;
    }
}
