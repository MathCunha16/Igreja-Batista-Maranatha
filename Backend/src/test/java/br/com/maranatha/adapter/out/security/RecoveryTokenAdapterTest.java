package br.com.maranatha.adapter.out.security;

import br.com.maranatha.application.exception.InvalidTokenException;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.infrastructure.configuration.properties.SecurityProperties;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecoveryTokenAdapterTest {

    @Mock
    private SecurityProperties securityProperties;

    private RecoveryTokenAdapter adapter;

    private final String jwtRecoverySecret = "super-secret-key-that-is-at-least-256-bits-long-for-hmac";

    @BeforeEach
    void setUp() {
        adapter = new RecoveryTokenAdapter(securityProperties);
    }

    @Test
    @DisplayName("Should generate recovery token successfully")
    void shouldGenerateRecoveryTokenSuccessfully() {
        // ARRANGE
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setHashedPassword("bcryptHashedPasswordMock");

        when(securityProperties.getJwtRecoverySecret()).thenReturn(jwtRecoverySecret);

        // ACT
        String token = adapter.generateRecoveryToken(user);

        // ASSERT
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    @DisplayName("Should extract user id successfully from valid token")
    void shouldExtractUserIdSuccessfully() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setHashedPassword("bcryptHashedPasswordMock");

        when(securityProperties.getJwtRecoverySecret()).thenReturn(jwtRecoverySecret);
        String token = adapter.generateRecoveryToken(user);

        // ACT
        UUID extractedId = adapter.extractUserId(token);

        // ASSERT
        assertEquals(userId, extractedId);
    }

    @Test
    @DisplayName("Should throw InvalidTokenException when extracting user id from malformed token")
    void shouldThrowExceptionWhenTokenIsMalformed() {
        // ACT & ASSERT
        assertThrows(InvalidTokenException.class, () -> adapter.extractUserId("invalid.token.string"));
    }

    @Test
    @DisplayName("Should validate recovery token successfully when signature and expiration are valid")
    void shouldValidateRecoveryTokenSuccessfully() {
        // ARRANGE
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setHashedPassword("bcryptHashedPasswordMock");

        when(securityProperties.getJwtRecoverySecret()).thenReturn(jwtRecoverySecret);
        String token = adapter.generateRecoveryToken(user);

        // ACT & ASSERT
        assertDoesNotThrow(() -> adapter.validateRecoveryToken(token, user));
    }

    @Test
    @DisplayName("Should throw InvalidTokenException when validating expired token")
    void shouldThrowExceptionWhenValidatingExpiredToken() throws JOSEException {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        String hashedPassword = "bcryptHashedPasswordMock";
        User user = new User();
        user.setId(userId);
        user.setHashedPassword(hashedPassword);

        // Build an expired token manually
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer("br.com.maranatha")
                .issueTime(new Date(System.currentTimeMillis() - 20000))
                .expirationTime(new Date(System.currentTimeMillis() - 10000)) // expired 10s ago
                .subject(userId.toString())
                .build();

        Payload payload = new Payload(claims.toJSONObject());
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);
        JWSObject jwsObject = new JWSObject(header, payload);

        String dynamicSecret = jwtRecoverySecret + hashedPassword;
        jwsObject.sign(new MACSigner(dynamicSecret.getBytes(StandardCharsets.UTF_8)));
        String expiredToken = jwsObject.serialize();

        when(securityProperties.getJwtRecoverySecret()).thenReturn(jwtRecoverySecret);

        // ACT & ASSERT
        assertThrows(InvalidTokenException.class, () -> adapter.validateRecoveryToken(expiredToken, user));
    }

    @Test
    @DisplayName("Should throw InvalidTokenException when password hash has changed (signature invalidation)")
    void shouldThrowExceptionWhenPasswordHashChanged() {
        // ARRANGE
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setHashedPassword("oldHashedPassword");

        when(securityProperties.getJwtRecoverySecret()).thenReturn(jwtRecoverySecret);
        // Generate token signed with old password hash
        String token = adapter.generateRecoveryToken(user);

        // Change the user's password hash (representing a password reset or change)
        user.setHashedPassword("newHashedPassword");

        // ACT & ASSERT
        assertThrows(InvalidTokenException.class, () -> adapter.validateRecoveryToken(token, user));
    }

    @Test
    @DisplayName("Should throw InvalidTokenException when token format is completely invalid during validation")
    void shouldThrowExceptionWhenTokenIsInvalidDuringValidation() {
        // ARRANGE
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setHashedPassword("hash");

        // ACT & ASSERT
        assertThrows(InvalidTokenException.class, () -> adapter.validateRecoveryToken("completely-invalid-token", user));
    }
}
