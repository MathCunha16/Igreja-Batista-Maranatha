package br.com.maranatha.adapter.in.web.auth;

import br.com.maranatha.adapter.in.web.auth.dto.*;
import br.com.maranatha.adapter.out.persistence.email.EmailLogEntity;
import br.com.maranatha.adapter.out.persistence.email.SpringDataEmailLogRepository;
import br.com.maranatha.application.port.out.persistence.RefreshTokenRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.RefreshToken;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private RefreshTokenRepositoryPort refreshTokenRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    @Autowired
    private SpringDataEmailLogRepository emailLogRepository;

    @Test
    @DisplayName("Should login successfully and return tokens")
    void shouldLoginSuccessfully() throws Exception{
        // ARRANGE
        String rawPassword = "Password123";
        createAndSaveUser("User Success Login", "login@gmail.com", rawPassword);

        LoginRequest request = new LoginRequest("login@gmail.com", rawPassword);

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresIn").isNumber())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());

    }

    @Test
    @DisplayName("Should return 401 Unauthorized with wrong password")
    void shouldFailLoginWithWrongPassword() throws Exception{
        // ARRANGE
        createAndSaveUser("Gandolf the white", "gandolf@outlook.com", "Password123");

        LoginRequest request = new LoginRequest("gandolf@outlook.com", "wrong_password");

        // ACT & ASSERT

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());

    }

    @Test
    @DisplayName("Should refresh token successfully using a valid refresh token")
    void shouldRefreshTokenSuccessfully() throws Exception {
        // ARRANGE
        createAndSaveUser("User Refresh", "refresh@test.com", "123456");
        TokenPair tokens = performLoginAndGetTokens("refresh@test.com", "123456");

        RefreshTokenRequest request = new RefreshTokenRequest(tokens.refreshToken());

        // ACT
        String response = mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresIn").isNumber())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = jsonMapper.readTree(response);
        String newRefreshToken = json.get("refreshToken").asString();

        // ASSERT — SIDE EFFECTS

        Optional<RefreshToken> oldToken = refreshTokenRepositoryPort.findByToken(tokens.refreshToken());
        Assertions.assertTrue(oldToken.isEmpty(),
                "Old refresh token should be invalidated after refresh");

        Optional<RefreshToken> persistedNewToken = refreshTokenRepositoryPort.findByToken(newRefreshToken);
        Assertions.assertTrue(persistedNewToken.isPresent(),
                "New refresh token should be persisted after refresh");

        assertNotEquals(tokens.refreshToken(), newRefreshToken,
                "New refresh token must be different from the old one"
        );
    }

    @Test
    @DisplayName("Should logout successfully and remove token from database")
    void shouldLogoutSuccessfully() throws Exception {
        // ARRANGE
        createAndSaveUser("User Logout", "logout@test.com", "password");
        TokenPair tokens = performLoginAndGetTokens("logout@test.com", "password");

        // ASSERT (SIDE EFFECT)
        Optional<RefreshToken> currentToken = refreshTokenRepositoryPort.findByToken(tokens.refreshToken());
        Assertions.assertTrue(currentToken.isPresent(), "Refresh token should exist in DB before logout");

        LogoutRequest request = new LogoutRequest(tokens.refreshToken());

        // ACT
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + tokens.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        // ASSERT (SIDE EFFECT)
        Optional<RefreshToken> previousToken = refreshTokenRepositoryPort.findByToken(tokens.refreshToken());
        Assertions.assertTrue(previousToken.isEmpty(), "Refresh token should be deleted from DB after logout");
    }

    @Test
    @DisplayName("Should complete password recovery flow successfully end-to-end")
    void shouldCompletePasswordRecoveryFlowSuccessfully() throws Exception {
        // ARRANGE
        String email = "recovery@test.com";
        String oldPassword = "OldPassword123";
        String newPassword = "NewPassword1234";
        createAndSaveUser("User Recovery", email, oldPassword);

        // 1. Request recovery link
        ForgotPasswordRequest forgotRequest = new ForgotPasswordRequest(email);
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(forgotRequest)))
                .andExpect(status().isOk());

        // 2. Fetch the generated email log to extract the token
        List<EmailLogEntity> emailLogs = emailLogRepository.findAll();
        Assertions.assertEquals(1, emailLogs.size(), "An email log should be generated");
        EmailLogEntity log = emailLogs.getFirst();
        Assertions.assertEquals(email, log.getRecipient());

        String recoveryLink = (String) log.getTemplateVariables().get("recoveryLink");
        Assertions.assertNotNull(recoveryLink);
        String token = recoveryLink.substring(recoveryLink.indexOf("token=") + 6);
        Assertions.assertFalse(token.isBlank(), "Recovery token must not be blank");

        // 3. Reset the password using the token
        ResetPasswordRequest resetRequest = new ResetPasswordRequest(token, newPassword);
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(resetRequest)))
                .andExpect(status().isOk());

        // 4. Try to login with old password - should fail
        LoginRequest loginOldRequest = new LoginRequest(email, oldPassword);
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(loginOldRequest)))
                .andExpect(status().isUnauthorized());

        // 5. Try to login with new password - should succeed
        LoginRequest loginNewRequest = new LoginRequest(email, newPassword);
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(loginNewRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());

        // 6. Try to reuse the token - should fail (single-use constraint)
        ResetPasswordRequest reuseRequest = new ResetPasswordRequest(token, "AnotherNewPassword123");
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(reuseRequest)))
                .andExpect(status().isBadRequest());
    }

    // Helpers methods

    private void createAndSaveUser(String name, String email, String password) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName(name);
        user.setEmail(email);
        user.setHashedPassword(passwordEncoderPort.encode(password));
        user.setRole(UserRole.MEMBER);
        user.setCreatedAt(LocalDateTime.now());
        userRepositoryPort.save(user);
    }

    private TokenPair performLoginAndGetTokens(String email, String password) throws Exception {
        LoginRequest loginReq = new LoginRequest(email, password);

        String responseString = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode jsonNode = jsonMapper.readTree(responseString);
        return new TokenPair(
                jsonNode.get("accessToken").asString(),
                jsonNode.get("refreshToken").asString()
        );
    }

    // internal record for help
    private record TokenPair(String accessToken, String refreshToken) {}
}