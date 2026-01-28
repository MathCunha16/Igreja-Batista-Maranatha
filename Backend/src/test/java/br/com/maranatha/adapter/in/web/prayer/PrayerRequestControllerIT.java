package br.com.maranatha.adapter.in.web.prayer;

import br.com.maranatha.adapter.in.web.prayer.dto.CreatePrayerRequestWebDTO;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.PrayerRequest;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.PrayerStatus;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for PrayerRequestController.
 * 
 * Note: This test class uses @Transactional to ensure proper test isolation.
 * Each test method runs in its own transaction that is rolled back after completion,
 * preventing test data from polluting subsequent tests. This is particularly important
 * for tests that verify exact counts and pagination behavior.
 */
@Transactional
class PrayerRequestControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private PrayerRequestRepositoryPort prayerRequestRepositoryPort;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    @Test
    @DisplayName("Should create a prayer request successfully as authenticated user")
    void shouldCreatePrayerRequestAsAuthenticatedUser() throws Exception {
        // ARRANGE
        User savedUser = createAndSaveUser("John Doe", "john@example.com");

        CreatePrayerRequestWebDTO request = new CreatePrayerRequestWebDTO(
                "Please pray for my family's health and well-being.",
                false,
                false,
                null  // authorName is ignored for authenticated users
        );

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/prayer-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should create a prayer request successfully as guest (unauthenticated)")
    void shouldCreatePrayerRequestAsGuest() throws Exception {
        // ARRANGE
        CreatePrayerRequestWebDTO request = new CreatePrayerRequestWebDTO(
                "Please pray for my family's health and well-being.",
                false,
                false,
                "Guest User"
        );

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/prayer-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should create an anonymous prayer request")
    void shouldCreateAnonymousPrayerRequest() throws Exception {
        // ARRANGE
        User savedUser = createAndSaveUser("Jane Doe", "jane@example.com");

        CreatePrayerRequestWebDTO request = new CreatePrayerRequestWebDTO(
                "Please pray for healing and restoration in my life.",
                true,  // anonymous
                false,
                null
        );

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/prayer-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should create a private prayer request")
    void shouldCreatePrivatePrayerRequest() throws Exception {
        // ARRANGE
        User savedUser = createAndSaveUser("Private User", "private@example.com");

        CreatePrayerRequestWebDTO request = new CreatePrayerRequestWebDTO(
                "This is a private prayer request only for pastors and intercessors.",
                false,
                true,  // private
                null
        );

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/prayer-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when creating prayer request with invalid data")
    void shouldReturnBadRequestWhenDataIsInvalid() throws Exception {
        // ARRANGE
        User savedUser = createAndSaveUser("Test User", "test@example.com");

        CreatePrayerRequestWebDTO invalidRequest = new CreatePrayerRequestWebDTO(
                "Short",  // Too short (min 10 characters)
                null,  // isAnonymous is required
                null,  // isPrivate is required
                null
        );

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/prayer-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(invalidRequest))
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should list public prayer requests with pagination")
    void shouldListPublicPrayerRequestsWithPagination() throws Exception {
        // ARRANGE - Create multiple public prayer requests
        createAndSavePrayerRequest("Prayer request 1", false, false, "User One");
        createAndSavePrayerRequest("Prayer request 2", false, false, "User Two");
        createAndSavePrayerRequest("Prayer request 3", false, false, "User Three");

        // ACT & ASSERT - Get first page with size 2
        mockMvc.perform(get("/api/v1/prayer-requests")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    @DisplayName("Should not include private prayer requests in public listing")
    void shouldNotIncludePrivateRequestsInPublicListing() throws Exception {
        // ARRANGE
        createAndSavePrayerRequest("Public prayer request", false, false, "Public User");
        createAndSavePrayerRequest("Private prayer request", false, true, "Private User");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/prayer-requests")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].text").value("Public prayer request"));
    }

    @Test
    @DisplayName("Should show 'Anônimo' for anonymous prayer requests in public listing")
    void shouldShowAnonimoForAnonymousRequests() throws Exception {
        // ARRANGE
        createAndSavePrayerRequest("Anonymous prayer request", true, false, "Real Name");
        createAndSavePrayerRequest("Normal prayer request", false, false, "Visible Name");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/prayer-requests")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[?(@.text == 'Anonymous prayer request')].authorName").value("Anônimo"))
                .andExpect(jsonPath("$.content[?(@.text == 'Normal prayer request')].authorName").value("Visible Name"));
    }

    @Test
    @DisplayName("Should use default pagination parameters when not provided")
    void shouldUseDefaultPaginationParameters() throws Exception {
        // ARRANGE - Create 15 prayer requests
        for (int i = 1; i <= 15; i++) {
            createAndSavePrayerRequest("Prayer request " + i, false, false, "User " + i);
        }

        // ACT & ASSERT - Default should be page 0, size 10
        mockMvc.perform(get("/api/v1/prayer-requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.totalElements").value(15))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    @DisplayName("Should return empty page when no public prayer requests exist")
    void shouldReturnEmptyPageWhenNoPrayerRequestsExist() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/prayer-requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    // Helper Methods

    private User createAndSaveUser(String name, String email) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName(name);
        user.setEmail(email);
        user.setHashedPassword(passwordEncoderPort.encode("Password123"));
        user.setRole(UserRole.MEMBER);
        user.setCreatedAt(LocalDateTime.now());
        user.setProfileImageKey("defaults/user-avatar.png");

        return userRepositoryPort.save(user);
    }

    private void createAndSavePrayerRequest(String text, boolean isAnonymous, boolean isPrivate, String authorName) {
        PrayerRequest prayerRequest = new PrayerRequest();
        prayerRequest.setId(UUID.randomUUID());
        prayerRequest.setRequestText(text);
        prayerRequest.setAnonymous(isAnonymous);
        prayerRequest.setPrivate(isPrivate);
        prayerRequest.setAuthorName(authorName);
        prayerRequest.setUserId(null);  // Guest request
        prayerRequest.setStatus(PrayerStatus.RECEIVED);
        prayerRequest.setCreatedAt(LocalDateTime.now());

        prayerRequestRepositoryPort.save(prayerRequest);
    }
}
