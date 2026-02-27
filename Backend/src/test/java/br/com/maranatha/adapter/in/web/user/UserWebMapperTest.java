package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.UrlMapperConfig;
import br.com.maranatha.adapter.in.web.user.dto.UserDetailResponse;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class UserWebMapperTest {

    private UserWebMapper mapper;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        mapper = Mappers.getMapper(UserWebMapper.class);

        StorageProperties storageProperties = new StorageProperties();
        storageProperties.setPublicUrl("https://storage.example.com");

        UrlMapperConfig urlMapperConfig = new UrlMapperConfig(storageProperties);
        Field field = mapper.getClass().getDeclaredField("urlMapperConfig");
        field.setAccessible(true);
        field.set(mapper, urlMapperConfig);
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

}
