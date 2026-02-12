package br.com.maranatha.adapter.in.web.prayer;

import br.com.maranatha.adapter.in.web.prayer.dto.CreatePrayerRequestWebDTO;
import br.com.maranatha.adapter.in.web.prayer.dto.UpdatePrayerRequestStatusWebDTO;
import br.com.maranatha.adapter.out.persistence.prayer.SpringDataPrayerRequestRepository;
import br.com.maranatha.application.port.out.persistence.PrayerRequestRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.PrayerRequest;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.PrayerStatus;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PrayerRequestControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private PrayerRequestRepositoryPort prayerRequestRepositoryPort;

    @Autowired
    private SpringDataPrayerRequestRepository jpaPrayerRepository;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    @BeforeEach
    void setUp() {
        jpaPrayerRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create a public prayer request successfully (Anonymous User)")
    void shouldCreatePublicPrayerRequestAnonymous() throws Exception {
        // ARRANGE
        CreatePrayerRequestWebDTO request = new CreatePrayerRequestWebDTO(
                "Please pray for my health and family.",
                false,
                false,
                "John Visitor"
        );

        // ACT
        mockMvc.perform(post("/api/v1/prayer-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))

                // ASSERT HTTP
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/prayer-requests/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value(request.text()));

        // ASSERT DATABASE
        var requests = prayerRequestRepositoryPort.findAllPublic(0, 10);
        Optional<PrayerRequest> savedOpt = requests.stream()
                .filter(p -> p.getRequestText().equals(request.text()))
                .findFirst();

        assertTrue(savedOpt.isPresent(), "Prayer request should be persisted");
        PrayerRequest saved = savedOpt.get();
        assertEquals(request.authorName(), saved.getAuthorName());
        assertNull(saved.getUserId());
        assertEquals(PrayerStatus.RECEIVED, saved.getStatus());
    }

    @Test
    @DisplayName("Should create a private prayer request successfully (Authenticated User)")
    void shouldCreatePrivatePrayerRequestAuthenticated() throws Exception {
        // ARRANGE
        User user = createAndSaveUser("Member User", "member@email.com", UserRole.MEMBER);

        CreatePrayerRequestWebDTO request = new CreatePrayerRequestWebDTO(
                "Private prayer for personal matters.",
                true,
                true,
                "Ignored Name"
        );

        // ACT
        mockMvc.perform(post("/api/v1/prayer-requests")
                        .with(jwt().jwt(builder -> builder.subject(user.getId().toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))

                // ASSERT HTTP
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/prayer-requests/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value(request.text()));

        // ASSERT DATABASE
        var requests = prayerRequestRepositoryPort.findAllByUserId(user.getId(), 0, 10);
        assertFalse(requests.isEmpty(), "User should have prayer requests");

        PrayerRequest saved = requests.iterator().next();
        assertEquals(request.text(), saved.getRequestText());
        assertEquals(user.getId(), saved.getUserId());
        assertTrue(saved.isPrivate());
        assertTrue(saved.isAnonymous());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when creating prayer request with invalid data")
    void shouldReturnBadRequestWhenDataIsInvalid() throws Exception {
        // ARRANGE
        CreatePrayerRequestWebDTO invalidRequest = new CreatePrayerRequestWebDTO(
                "Short",
                null,
                null,
                ""
        );

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/prayer-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should list public prayer requests correctly")
    void shouldListPublicRequests() throws Exception {
        // ARRANGE
        createAndSavePrayer(null, "Public Request A", "Author A", false, false, PrayerStatus.RECEIVED);
        createAndSavePrayer(null, "Private Request B", "Author B", false, true, PrayerStatus.RECEIVED);

        // ACT
        mockMvc.perform(get("/api/v1/prayer-requests")
                        .with(jwt())
                        .param("page", "0")
                        .param("size", "10"))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].text").value("Public Request A"))
                .andExpect(jsonPath("$.content[0].authorName").value("Author A"));
    }

    @Test
    @DisplayName("Should list all requests for ADMIN (including private ones)")
    void shouldListAllRequestsForAdmin() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin User", "admin@email.com", UserRole.ADMIN);
        createAndSavePrayer(null, "Public Req", "User A", false, false, PrayerStatus.RECEIVED);
        createAndSavePrayer(null, "Private Req", "User B", false, true, PrayerStatus.RECEIVED);

        // ACT
        mockMvc.perform(get("/api/v1/prayer-requests/admin")
                        .with(jwt().jwt(builder -> builder.subject(admin.getId().toString())
                                .claim("scope", "ADMIN")))
                        .param("page", "0")
                        .param("size", "10"))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to list all requests")
    void shouldReturnForbiddenForNonAdminListAll() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/prayer-requests/admin")
                        .with(jwt().jwt(builder -> builder.subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should list authenticated user's own requests")
    void shouldListMineRequests() throws Exception {
        // ARRANGE
        User me = createAndSaveUser("Me", "me@test.com", UserRole.MEMBER);
        User other = createAndSaveUser("Other", "other@test.com", UserRole.MEMBER);

        createAndSavePrayer(me, "My Request", "Me", false, false, PrayerStatus.RECEIVED);
        createAndSavePrayer(other, "Other Request", "Other", false, false, PrayerStatus.RECEIVED);

        // ACT
        mockMvc.perform(get("/api/v1/prayer-requests/mine")
                        .with(jwt().jwt(builder -> builder.subject(me.getId().toString()))))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].text").value("My Request"));
    }

    @Test
    @DisplayName("Should delete own prayer request successfully")
    void shouldDeleteOwnPrayerRequest() throws Exception {
        // ARRANGE
        User user = createAndSaveUser("User Delete", "delete@test.com", UserRole.MEMBER);
        PrayerRequest prayer = createAndSavePrayer(user, "To Delete", "User", false, false, PrayerStatus.RECEIVED);

        // ACT
        mockMvc.perform(delete("/api/v1/prayer-requests/{id}", prayer.getId())
                        .with(jwt().jwt(builder -> builder.subject(user.getId().toString()))))
                .andExpect(status().isNoContent());

        // ASSERT DATABASE
        Optional<PrayerRequest> deleted = prayerRequestRepositoryPort.findById(prayer.getId());
        assertTrue(deleted.isEmpty(), "Prayer request should be deleted from DB");
    }

    @Test
    @DisplayName("Should return 403 Forbidden when trying to delete another user's request")
    void shouldReturnForbiddenWhenDeletingOthersRequest() throws Exception {
        // ARRANGE
        User victim = createAndSaveUser("Victim", "victim@test.com", UserRole.MEMBER);
        User attacker = createAndSaveUser("Attacker", "attacker@test.com", UserRole.MEMBER);
        PrayerRequest prayer = createAndSavePrayer(victim, "Victim's Prayer", "Victim", false, false, PrayerStatus.RECEIVED);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/prayer-requests/{id}", prayer.getId())
                        .with(jwt().jwt(builder -> builder.subject(attacker.getId().toString()))))
                .andExpect(status().isForbidden());

        // ASSERT DATABASE (Check it wasn't deleted)
        assertTrue(prayerRequestRepositoryPort.findById(prayer.getId()).isPresent());
    }

    @Test
    @DisplayName("Should update prayer status successfully (Admin Only)")
    void shouldUpdatePrayerStatusAsAdmin() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin Update", "adminup@test.com", UserRole.ADMIN);
        PrayerRequest prayer = createAndSavePrayer(null, "Please Pray", "Anon", false, false, PrayerStatus.RECEIVED);

        UpdatePrayerRequestStatusWebDTO request = new UpdatePrayerRequestStatusWebDTO(PrayerStatus.PRAYED);

        // ACT
        mockMvc.perform(patch("/api/v1/prayer-requests/{id}/status", prayer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder.subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PRAYED"));

        // ASSERT DATABASE
        PrayerRequest updated = prayerRequestRepositoryPort.findById(prayer.getId()).orElseThrow();
        assertEquals(PrayerStatus.PRAYED, updated.getStatus());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to update status")
    void shouldReturnForbiddenForNonAdminStatusUpdate() throws Exception {
        // ARRANGE
        User user = createAndSaveUser("Normal User", "user@test.com", UserRole.MEMBER);
        PrayerRequest prayer = createAndSavePrayer(user, "My Request", "User", false, false, PrayerStatus.RECEIVED);

        UpdatePrayerRequestStatusWebDTO request = new UpdatePrayerRequestStatusWebDTO(PrayerStatus.PRAYED);

        // ACT & ASSERT
        mockMvc.perform(patch("/api/v1/prayer-requests/{id}/status", prayer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder.subject(user.getId().toString()))))
                .andExpect(status().isForbidden());
    }

    // --- Helpers Methods ---

    private User createAndSaveUser(String name, String email, UserRole role) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName(name);
        user.setEmail(email);
        user.setHashedPassword(passwordEncoderPort.encode("Password123"));
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());

        return userRepositoryPort.save(user);
    }

    private PrayerRequest createAndSavePrayer(User user, String text, String authorName, boolean isAnonymous, boolean isPrivate, PrayerStatus status) {
        PrayerRequest prayer = new PrayerRequest();
        prayer.setId(UUID.randomUUID());
        prayer.setUserId(user != null ? user.getId() : null);
        prayer.setRequestText(text);
        prayer.setAuthorName(authorName);
        prayer.setAnonymous(isAnonymous);
        prayer.setPrivate(isPrivate);
        prayer.setStatus(status);
        prayer.setCreatedAt(LocalDateTime.now());

        prayerRequestRepositoryPort.save(prayer);
        return prayer;
    }
}