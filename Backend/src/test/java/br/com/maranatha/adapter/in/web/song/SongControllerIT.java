package br.com.maranatha.adapter.in.web.song;

import br.com.maranatha.adapter.in.web.song.dto.CreateSongRequest;
import br.com.maranatha.adapter.in.web.song.dto.UpdateSongRequest;
import br.com.maranatha.adapter.out.persistence.song.SongEntity;
import br.com.maranatha.adapter.out.persistence.song.SpringDataSongRepository;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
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

@DisplayName("Integration Tests for SongController")
class SongControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private SpringDataSongRepository jpaSongRepository;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    // ========== CREATE TESTS ==========

    @Test
    @DisplayName("Should create a song successfully (Admin Only)")
    void shouldCreateSongSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin User", "admin@test.com", UserRole.ADMIN);
        CreateSongRequest request = new CreateSongRequest("Way Maker", "Leeland");

        // ACT
        mockMvc.perform(post("/api/v1/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/songs/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value(request.title()))
                .andExpect(jsonPath("$.artist").value(request.artist()));

        // ASSERT DATABASE
        var songs = jpaSongRepository.findAll();
        assertFalse(songs.isEmpty());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when creating without token")
    void shouldReturn401WhenCreatingWithoutToken() throws Exception {
        mockMvc.perform(post("/api/v1/songs"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when creating song with invalid data")
    void shouldReturnBadRequestWhenDataIsInvalid() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        CreateSongRequest invalidRequest = new CreateSongRequest("", "");

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(invalidRequest))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to create song")
    void shouldReturnForbiddenForNonAdminCreate() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        CreateSongRequest request = new CreateSongRequest("Song", "Artist");

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== UPDATE TESTS ==========

    @Test
    @DisplayName("Should update a song successfully (Admin Only)")
    void shouldUpdateSongSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        SongEntity song = createAndSaveSongEntity("Old Title", "Old Artist");
        UpdateSongRequest request = new UpdateSongRequest("New Title", "New Artist");

        // ACT
        mockMvc.perform(patch("/api/v1/songs/{id}", song.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"))
                .andExpect(jsonPath("$.artist").value("New Artist"));
    }

    @Test
    @DisplayName("Should return 404 Not Found when updating non-existent song")
    void shouldReturnNotFoundWhenUpdatingNonExistent() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        UpdateSongRequest request = new UpdateSongRequest("Title", "Artist");

        // ACT & ASSERT
        mockMvc.perform(patch("/api/v1/songs/{id}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to update song")
    void shouldReturnForbiddenForNonAdminUpdate() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        SongEntity song = createAndSaveSongEntity("Title", "Artist");
        UpdateSongRequest request = new UpdateSongRequest("New Title", "New Artist");

        // ACT & ASSERT
        mockMvc.perform(patch("/api/v1/songs/{id}", song.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when updating without token")
    void shouldReturn401WhenUpdatingWithoutToken() throws Exception {
        mockMvc.perform(patch("/api/v1/songs/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    // ========== GET BY ID TESTS ==========

    @Test
    @DisplayName("Should get song by ID successfully")
    void shouldGetSongByIdSuccessfully() throws Exception {
        // ARRANGE
        SongEntity song = createAndSaveSongEntity("Way Maker", "Leeland");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/songs/{id}", song.getId())
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(song.getId().toString()))
                .andExpect(jsonPath("$.title").value("Way Maker"));
    }

    @Test
    @DisplayName("Should return 404 Not Found on get by non-existent ID")
    void shouldReturnNotFoundOnGetById() throws Exception {
        mockMvc.perform(get("/api/v1/songs/{id}", UUID.randomUUID())
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when getting by ID without token")
    void shouldReturn401WhenGettingByIdWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/songs/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    // ========== LIST AND SEARCH TESTS ==========

    @Test
    @DisplayName("Should list all songs with pagination")
    void shouldListAllSongsWithPagination() throws Exception {
        // ARRANGE
        createAndSaveSongEntity("Song 1", "Artist 1");
        createAndSaveSongEntity("Song 2", "Artist 2");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/songs")
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("Should search songs by term")
    void shouldSearchSongsByTerm() throws Exception {
        // ARRANGE
        createAndSaveSongEntity("Way Maker", "Leeland");
        createAndSaveSongEntity("Holy Forever", "Chris Tomlin");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/songs/search")
                        .param("query", "Maker")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Way Maker"));
    }

    // ========== DELETE TESTS ==========

    @Test
    @DisplayName("Should delete a song successfully (Admin Only)")
    void shouldDeleteSongSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        SongEntity song = createAndSaveSongEntity("Title", "Artist");

        // ACT
        mockMvc.perform(delete("/api/v1/songs/{id}", song.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNoContent());

        // ASSERT DATABASE
        assertFalse(jpaSongRepository.existsById(song.getId()));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to delete song")
    void shouldReturnForbiddenForNonAdminDelete() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        SongEntity song = createAndSaveSongEntity("Title", "Artist");

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/songs/{id}", song.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 Not Found when deleting non-existent song")
    void shouldReturnNotFoundOnDelete() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/songs/{id}", UUID.randomUUID())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when deleting without token")
    void shouldReturn401WhenDeletingWithoutToken() throws Exception {
        mockMvc.perform(delete("/api/v1/songs/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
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

    private SongEntity createAndSaveSongEntity(String title, String artist) {
        SongEntity entity = new SongEntity();
        entity.setId(UUID.randomUUID());
        entity.setTitle(title);
        entity.setArtist(artist);
        entity.setCreatedAt(LocalDateTime.now());
        return jpaSongRepository.save(entity);
    }
}
