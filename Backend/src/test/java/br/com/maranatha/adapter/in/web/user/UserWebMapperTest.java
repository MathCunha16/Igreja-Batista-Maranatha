package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.user.dto.UserDetailResponse;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class UserWebMapperTest {

    private UserWebMapper mapper;
    private StorageProperties storageProperties;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(UserWebMapper.class);
        storageProperties = new StorageProperties();
        storageProperties.setPublicUrl("https://storage.example.com");
        mapper.storageProperties = storageProperties;
    }

    @Test
    @DisplayName("Should mask CPF correctly when CPF is valid (Raw Numbers)")
    void shouldMaskValidRawCpf() {
        // ARRANGE
        String rawCpf = "12345678900";
        User user = new User();
        user.setCpf(rawCpf);

        // ACT
        UserDetailResponse response = mapper.toDetailResponse(user);

        // ASSERT
        assertNotNull(response);
        assertEquals("***.***.789-**", response.cpf());
    }

    @Test
    @DisplayName("Should handle null CPF safely")
    void shouldHandleNullCpf() {
        // ARRANGE
        User user = new User();
        user.setCpf(null);

        // ACT
        UserDetailResponse response = mapper.toDetailResponse(user);

        // ASSERT
        assertNull(response.cpf());
    }

    @Test
    @DisplayName("Should handle blank CPF safely")
    void shouldHandleBlankCpf() {
        // ARRANGE
        User user = new User();
        user.setCpf("");

        // ACT
        UserDetailResponse response = mapper.toDetailResponse(user);

        // ASSERT
        assertNull(response.cpf());
    }

    @ParameterizedTest
    @DisplayName("Should return 'N/A' for any CPF shorter than 11 characters")
    @ValueSource(strings = {
            "1",
            "123",
            "123456789",
            "1234567890"
    })
    void shouldReturnNAWhenCpfIsShort(String shortCpf) {
        // ARRANGE
        User user = new User();
        user.setCpf(shortCpf);

        // ACT
        UserDetailResponse response = mapper.toDetailResponse(user);

        // ASSERT
        assertEquals("N/A", response.cpf());
    }

    @Test
    @DisplayName("Should return null for null key")
    void shouldReturnNullForNullKey() {
        // ACT
        String result = mapper.getFullUrl(null);

        // ASSERT
        assertNull(result);
    }

    @Test
    @DisplayName("Should return the same URL if key starts with http")
    void shouldReturnSameUrlForHttpKey() {
        // ARRANGE
        String httpUrl = "https://external.example.com/image.jpg";

        // ACT
        String result = mapper.getFullUrl(httpUrl);

        // ASSERT
        assertEquals(httpUrl, result);
    }

    @Test
    @DisplayName("Should construct full URL correctly with simple key")
    void shouldConstructFullUrlWithSimpleKey() {
        // ARRANGE
        String key = "users/profile/image.jpg";

        // ACT
        String result = mapper.getFullUrl(key);

        // ASSERT
        assertEquals("https://storage.example.com/users/profile/image.jpg", result);
    }

    @Test
    @DisplayName("Should properly encode special characters in key")
    void shouldEncodeSpecialCharactersInKey() {
        // ARRANGE
        String key = "users/profile/image with spaces.jpg";

        // ACT
        String result = mapper.getFullUrl(key);

        // ASSERT
        assertTrue(result.contains("image%20with%20spaces.jpg"));
    }

    @Test
    @DisplayName("Should handle baseUrl with trailing slash")
    void shouldHandleBaseUrlWithTrailingSlash() {
        // ARRANGE
        storageProperties.setPublicUrl("https://storage.example.com/");
        String key = "image.jpg";

        // ACT
        String result = mapper.getFullUrl(key);

        // ASSERT
        assertEquals("https://storage.example.com/image.jpg", result);
    }

    @Test
    @DisplayName("Should handle baseUrl without trailing slash")
    void shouldHandleBaseUrlWithoutTrailingSlash() {
        // ARRANGE
        storageProperties.setPublicUrl("https://storage.example.com");
        String key = "image.jpg";

        // ACT
        String result = mapper.getFullUrl(key);

        // ASSERT
        assertEquals("https://storage.example.com/image.jpg", result);
    }

    @Test
    @DisplayName("Should properly handle path traversal sequences")
    void shouldHandlePathTraversalSequences() {
        // ARRANGE
        String key = "../../../etc/passwd";

        // ACT
        String result = mapper.getFullUrl(key);

        // ASSERT
        // The URL should be properly encoded, path traversal is normalized
        assertNotNull(result);
        assertTrue(result.startsWith("https://storage.example.com/"));
    }

    @Test
    @DisplayName("Should handle key with leading slash")
    void shouldHandleKeyWithLeadingSlash() {
        // ARRANGE
        String key = "/users/profile/image.jpg";

        // ACT
        String result = mapper.getFullUrl(key);

        // ASSERT
        assertEquals("https://storage.example.com/users/profile/image.jpg", result);
        assertFalse(result.contains("//users")); // No double slashes
    }

}