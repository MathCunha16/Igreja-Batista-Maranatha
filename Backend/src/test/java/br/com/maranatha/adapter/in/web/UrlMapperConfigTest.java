package br.com.maranatha.adapter.in.web;

import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UrlMapperConfigTest {

    private UrlMapperConfig mapperConfig;
    private StorageProperties storageProperties;

    @BeforeEach
    void setUp() {
        storageProperties = new StorageProperties();
        storageProperties.setPublicUrl("https://storage.example.com");
        mapperConfig = new UrlMapperConfig(storageProperties);
    }

    @Test
    @DisplayName("Should return null for null key")
    void shouldReturnNullForNullKey() {
        String result = mapperConfig.getFullUrl(null);
        assertNull(result);
    }

    @Test
    @DisplayName("Should return the same URL if key starts with http")
    void shouldReturnSameUrlForHttpKey() {
        String httpUrl = "https://external.example.com/image.jpg";
        String result = mapperConfig.getFullUrl(httpUrl);
        assertEquals(httpUrl, result);
    }

    @Test
    @DisplayName("Should construct full URL correctly with simple key")
    void shouldConstructFullUrlWithSimpleKey() {
        String key = "users/profile/image.jpg";
        String result = mapperConfig.getFullUrl(key);
        assertEquals("https://storage.example.com/users/profile/image.jpg", result);
    }

    @Test
    @DisplayName("Should properly encode special characters in key")
    void shouldEncodeSpecialCharactersInKey() {
        String key = "users/profile/image with spaces.jpg";
        String result = mapperConfig.getFullUrl(key);
        assertTrue(result.contains("image%20with%20spaces.jpg"));
    }

    @Test
    @DisplayName("Should handle baseUrl with trailing slash")
    void shouldHandleBaseUrlWithTrailingSlash() {
        storageProperties.setPublicUrl("https://storage.example.com/");
        String key = "image.jpg";
        String result = mapperConfig.getFullUrl(key);
        assertEquals("https://storage.example.com/image.jpg", result);
    }

    @Test
    @DisplayName("Should handle baseUrl without trailing slash")
    void shouldHandleBaseUrlWithoutTrailingSlash() {
        storageProperties.setPublicUrl("https://storage.example.com");
        String key = "image.jpg";
        String result = mapperConfig.getFullUrl(key);
        assertEquals("https://storage.example.com/image.jpg", result);
    }

    @Test
    @DisplayName("Should properly handle path traversal sequences")
    void shouldHandlePathTraversalSequences() {
        String key = "../../../etc/passwd";
        String result = mapperConfig.getFullUrl(key);
        assertNotNull(result);
        assertTrue(result.startsWith("https://storage.example.com/"));
    }

    @Test
    @DisplayName("Should handle key with leading slash")
    void shouldHandleKeyWithLeadingSlash() {
        String key = "/users/profile/image.jpg";
        String result = mapperConfig.getFullUrl(key);
        assertEquals("https://storage.example.com/users/profile/image.jpg", result);
        assertFalse(result.contains("//users"));
    }
}
