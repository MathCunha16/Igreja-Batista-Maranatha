package br.com.maranatha.adapter.in.web;

import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class UrlMapperConfig {

    private StorageProperties storageProperties;

    public UrlMapperConfig() {
    }

    @Autowired
    public UrlMapperConfig(StorageProperties storageProperties) {
        this.storageProperties = storageProperties;
    }

    @Named("fullUrl")
    public String getFullUrl(String key) {
        if (key == null) return null;
        if (key.startsWith("http")) return key;

        String baseUrl = storageProperties.getPublicUrl();
        String normalizedKey = key.startsWith("/") ? key.substring(1) : key;

        return UriComponentsBuilder.fromUriString(baseUrl)
                .path("/")
                .path(normalizedKey)
                .build()
                .encode()
                .toUriString();
    }
}
