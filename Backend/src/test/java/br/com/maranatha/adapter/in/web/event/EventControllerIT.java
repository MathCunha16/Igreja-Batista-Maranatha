package br.com.maranatha.adapter.in.web.event;

import br.com.maranatha.adapter.in.web.event.dto.CreateEventRequest;
import br.com.maranatha.adapter.in.web.event.dto.UpdateEventRequest;
import br.com.maranatha.adapter.in.web.event.dto.UpdateEventStatusRequest;
import br.com.maranatha.adapter.out.persistence.event.EventEntity;
import br.com.maranatha.adapter.out.persistence.event.SpringDataEventRepository;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Integration Tests for EventController")
class EventControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private SpringDataEventRepository jpaEventRepository;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    // ========== CREATE TESTS ==========

    @Test
    @DisplayName("Should create an event successfully (Admin Only)")
    void shouldCreateEventSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin User", "admin@test.com", UserRole.ADMIN);

        CreateEventRequest request = new CreateEventRequest(
                "Maranatha Youth Conference",
                "A conference for young people to grow in faith",
                "Maranatha Main Sanctuary",
                LocalDateTime.now().plusDays(30),
                LocalDateTime.now().plusDays(32)
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "banner.jpg",
                "image/jpeg",
                "banner-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        mockMvc.perform(multipart("/api/v1/events")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/events/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value(request.title()))
                .andExpect(jsonPath("$.slug").value("maranatha-youth-conference"));

        assertFalse(jpaEventRepository.findAll().isEmpty());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when creating without token")
    void shouldReturn401WhenCreatingWithoutToken() throws Exception {
        mockMvc.perform(multipart("/api/v1/events"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when creating with invalid data")
    void shouldReturn400WhenDataIsInvalid() throws Exception {
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        CreateEventRequest invalidRequest = new CreateEventRequest(
                "", // Blank title
                "sh", // Description too short
                "", // Location required
                null, // Date required
                null
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "banner.jpg",
                "image/jpeg",
                "banner-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(invalidRequest)
        );

        mockMvc.perform(multipart("/api/v1/events")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to create event")
    void shouldReturnForbiddenForNonAdminCreate() throws Exception {
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        CreateEventRequest request = new CreateEventRequest("Title", "Description long enough", "Location long enough", LocalDateTime.now(), null);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "banner.jpg",
                "image/jpeg",
                "banner-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile("request", "", "application/json", jsonMapper.writeValueAsBytes(request));

        mockMvc.perform(multipart("/api/v1/events")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== GET TESTS ==========

    @Test
    @DisplayName("Should list all events with pagination")
    void shouldListAllEventsWithPagination() throws Exception {
        createAndSaveEventEntity("Event 1", "event-1", "Description 1 long enough", "Location 1");
        createAndSaveEventEntity("Event 2", "event-2", "Description 2 long enough", "Location 2");

        mockMvc.perform(get("/api/v1/events")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));
    }

    @Test
    @DisplayName("Should get event by ID successfully")
    void shouldGetEventByIdSuccessfully() throws Exception {
        EventEntity event = createAndSaveEventEntity("Special Event", "special-event", "Description long enough", "Main Hall");

        mockMvc.perform(get("/api/v1/events/{id}", event.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(event.getId().toString()))
                .andExpect(jsonPath("$.title").value("Special Event"));
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent event by ID")
    void shouldReturnNotFoundOnGetById() throws Exception {
        mockMvc.perform(get("/api/v1/events/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get event by slug successfully")
    void shouldGetEventBySlugSuccessfully() throws Exception {
        createAndSaveEventEntity("Slug Event", "slug-event", "Description long enough", "Main Hall");

        mockMvc.perform(get("/api/v1/events/slug/{slug}", "slug-event"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("slug-event"))
                .andExpect(jsonPath("$.title").value("Slug Event"));
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent event by slug")
    void shouldReturnNotFoundOnGetBySlug() throws Exception {
        mockMvc.perform(get("/api/v1/events/slug/{slug}", "non-existent-slug"))
                .andExpect(status().isNotFound());
    }

    // ========== UPDATE TESTS ==========

    @Test
    @DisplayName("Should update an event successfully (Admin Only)")
    void shouldUpdateEventSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEventEntity("Old Title", "old-title", "Old Description long enough", "Old Location");

        UpdateEventRequest request = new UpdateEventRequest(
                "New Title",
                "New Description that is long enough",
                "New Location",
                null,
                null
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/events/{id}", event.getId())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"))
                .andExpect(jsonPath("$.description").value("New Description that is long enough"));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to update event")
    void shouldReturnForbiddenForNonAdminUpdate() throws Exception {
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEventEntity("Title", "slug", "Description long enough", "Location");
        UpdateEventRequest request = new UpdateEventRequest("New Title", null, null, null, null);

        MockMultipartFile requestPart = new MockMultipartFile("request", "", "application/json", jsonMapper.writeValueAsBytes(request));

        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/events/{id}", event.getId())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should update event status successfully (Admin Only)")
    void shouldUpdateEventStatusSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEventEntity("Status Event", "status-event", "Description long enough", "Location");

        UpdateEventStatusRequest request = new UpdateEventStatusRequest(false);

        mockMvc.perform(patch("/api/v1/events/{id}/status", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        EventEntity updated = jpaEventRepository.findById(event.getId()).orElseThrow();
        assertFalse(updated.isActive());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to update event status")
    void shouldReturnForbiddenForNonAdminUpdateStatus() throws Exception {
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEventEntity("Status Event", "status-event", "Description long enough", "Location");

        UpdateEventStatusRequest request = new UpdateEventStatusRequest(false);

        mockMvc.perform(patch("/api/v1/events/{id}/status", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== DELETE TESTS ==========

    @Test
    @DisplayName("Should delete an event successfully (Admin Only)")
    void shouldDeleteEventSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEventEntity("Delete Me", "delete-me", "Description long enough", "Location");

        mockMvc.perform(delete("/api/v1/events/{id}", event.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNoContent());

        assertFalse(jpaEventRepository.existsById(event.getId()));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to delete event")
    void shouldReturnForbiddenForNonAdminDelete() throws Exception {
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        EventEntity event = createAndSaveEventEntity("Delete Me", "delete-me", "Description long enough", "Location");

        mockMvc.perform(delete("/api/v1/events/{id}", event.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== HELPER METHODS ==========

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

    private EventEntity createAndSaveEventEntity(String title, String slug, String description, String location) {
        EventEntity entity = new EventEntity();
        entity.setId(UUID.randomUUID());
        entity.setTitle(title);
        entity.setSlug(slug);
        entity.setDescription(description);
        entity.setLocation(location);
        entity.setStartDate(LocalDateTime.now().plusDays(1));
        entity.setActive(true);
        entity.setBannerUrl("http://storage.com/banner.png");
        entity.setCreatedAt(LocalDateTime.now());
        return jpaEventRepository.save(entity);
    }
}
