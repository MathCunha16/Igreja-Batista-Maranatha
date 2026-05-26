package br.com.maranatha.adapter.in.web.culto;

import br.com.maranatha.adapter.in.web.culto.dto.*;
import br.com.maranatha.adapter.out.persistence.album.AlbumEntity;
import br.com.maranatha.adapter.out.persistence.album.SpringDataAlbumRepository;
import br.com.maranatha.adapter.out.persistence.culto.CultoEntity;
import br.com.maranatha.adapter.out.persistence.culto.CultoSetListId;
import br.com.maranatha.adapter.out.persistence.culto.CultoSetlistEntity;
import br.com.maranatha.adapter.out.persistence.culto.SpringDataCultoRepository;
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
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Integration Tests for CultoController")
class CultoControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private SpringDataCultoRepository jpaCultoRepository;

    @Autowired
    private SpringDataSongRepository jpaSongRepository;

    @Autowired
    private SpringDataAlbumRepository jpaAlbumRepository;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    // ========== CREATE TESTS ==========

    @Test
    @DisplayName("Should create a culto successfully with file (Admin Only)")
    void shouldCreateCultoSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin User", "admin@test.com", UserRole.ADMIN);

        CreateCultoRequest request = new CreateCultoRequest(
                "Sunday Morning Service",
                LocalDateTime.now().plusDays(1),
                "A powerful service with praise and word",
                "Pastor John Doe",
                "http://docs.com/123",
                "https://youtube.com/watch?v=12345678901",
                List.of()
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "thumbnail.jpg",
                "image/jpeg",
                "image-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        // ACT
        mockMvc.perform(multipart("/api/v1/cultos")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/cultos/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value(request.title()))
                .andExpect(jsonPath("$.preacherName").value(request.preacherName()));

        // ASSERT DATABASE
        var cultos = jpaCultoRepository.findAll();
        assertFalse(cultos.isEmpty());
        assertEquals(request.title(), cultos.getFirst().getTitle());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when creating without token")
    void shouldReturn401WhenCreatingWithoutToken() throws Exception {
        mockMvc.perform(multipart("/api/v1/cultos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when creating culto with invalid data")
    void shouldReturnBadRequestWhenDataIsInvalid() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        CreateCultoRequest invalidRequest = new CreateCultoRequest(
                "", // Blank title
                null, // Date required
                "short", // Description too short
                "", // Preacher required
                null,
                null,
                null
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(invalidRequest)
        );

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/cultos")
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to create culto")
    void shouldReturnForbiddenForNonAdminCreate() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        CreateCultoRequest request = new CreateCultoRequest("Title", LocalDateTime.now(), "Description with enough length", "Preacher", null, null, null);

        MockMultipartFile requestPart = new MockMultipartFile("request", "", "application/json", jsonMapper.writeValueAsBytes(request));

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/cultos")
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== UPDATE TESTS ==========

    @Test
    @DisplayName("Should update a culto successfully (Admin Only)")
    void shouldUpdateCultoSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        CultoEntity culto = createAndSaveCultoEntity("Old Title", "Old Description with enough length", LocalDateTime.now(), "Old Preacher");

        UpdateCultoRequest request = new UpdateCultoRequest(
                "New Title",
                null,
                "New Description that is long enough",
                "New Preacher",
                null,
                null,
                null
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        // ACT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/cultos/{id}", culto.getId())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"))
                .andExpect(jsonPath("$.preacherName").value("New Preacher"));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to update culto")
    void shouldReturnForbiddenForNonAdminUpdate() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        CultoEntity culto = createAndSaveCultoEntity("Title", "Description long enough", LocalDateTime.now(), "Preacher");
        UpdateCultoRequest request = new UpdateCultoRequest("New Title", null, null, null, null, null, null);

        MockMultipartFile requestPart = new MockMultipartFile("request", "", "application/json", jsonMapper.writeValueAsBytes(request));

        // ACT & ASSERT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/cultos/{id}", culto.getId())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when updating without token")
    void shouldReturn401WhenUpdatingWithoutToken() throws Exception {
        mockMvc.perform(patch("/api/v1/cultos/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 404 Not Found when updating non-existent culto")
    void shouldReturnNotFoundWhenUpdatingNonExistent() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        UpdateCultoRequest request = new UpdateCultoRequest("Title", null, null, null, null, null, null);

        MockMultipartFile requestPart = new MockMultipartFile("request", "", "application/json", jsonMapper.writeValueAsBytes(request));

        // ACT & ASSERT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/cultos/{id}", UUID.randomUUID())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    // ========== DELETE TESTS ==========

    @Test
    @DisplayName("Should delete a culto successfully (Admin Only)")
    void shouldDeleteCultoSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        CultoEntity culto = createAndSaveCultoEntity("Title", "Description long enough", LocalDateTime.now(), "Preacher");

        // ACT
        mockMvc.perform(delete("/api/v1/cultos/{id}", culto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("false")
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isNoContent());

        // ASSERT DATABASE
        assertFalse(jpaCultoRepository.existsById(culto.getId()));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to delete culto")
    void shouldReturnForbiddenForNonAdminDelete() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        CultoEntity culto = createAndSaveCultoEntity("Title", "Description long enough", LocalDateTime.now(), "Preacher");

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/cultos/{id}", culto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("false")
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 Not Found when deleting non-existent culto")
    void shouldReturnNotFoundOnDelete() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/cultos/{id}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("false")
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when deleting without token")
    void shouldReturn401WhenDeletingWithoutToken() throws Exception {
        mockMvc.perform(delete("/api/v1/cultos/{id}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("false"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return linkedAlbumId when culto has linked album")
    void shouldReturnCultoByIdWithLinkedAlbumId() throws Exception {
        CultoEntity culto = createAndSaveCultoEntity("Evening Worship", "A great service today", LocalDateTime.now(), "Pr. Smith");
        AlbumEntity album = createAndSaveAlbumEntity("Album do culto", culto);

        mockMvc.perform(get("/api/v1/cultos/{id}", culto.getId())
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(culto.getId().toString()))
                .andExpect(jsonPath("$.linkedAlbumId").value(album.getId().toString()));
    }

    // ========== GET BY ID TESTS ==========

    @Test
    @DisplayName("Should get culto by ID successfully")
    void shouldGetCultoByIdSuccessfully() throws Exception {
        // ARRANGE
        CultoEntity culto = createAndSaveCultoEntity("Morning Worship", "A great service today", LocalDateTime.now(), "Pr. Smith");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/cultos/{id}", culto.getId())
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(culto.getId().toString()))
                .andExpect(jsonPath("$.title").value("Morning Worship"));
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent culto")
    void shouldReturnNotFoundOnGetById() throws Exception {
        mockMvc.perform(get("/api/v1/cultos/{id}", UUID.randomUUID())
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    // ========== LIST AND SEARCH TESTS ==========

    @Test
    @DisplayName("Should list all cultos with pagination")
    void shouldListAllCultosWithPagination() throws Exception {
        // ARRANGE
        createAndSaveCultoEntity("Service 1", "Description 1 long enough", LocalDateTime.now().minusDays(1), "Preacher 1");
        createAndSaveCultoEntity("Service 2", "Description 2 long enough", LocalDateTime.now(), "Preacher 2");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/cultos")
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("Should search cultos by term")
    void shouldSearchCultosByTerm() throws Exception {
        // ARRANGE
        createAndSaveCultoEntity("Celebration Service", "Description long enough", LocalDateTime.now(), "Pastor John");
        createAndSaveCultoEntity("Youth Meeting", "Description long enough", LocalDateTime.now(), "Leader Mark");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/cultos/search")
                        .param("query", "Celebration")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Celebration Service"));
    }

    // ========== SETLIST TESTS ==========

    @Test
    @DisplayName("Should add song to setlist successfully (Admin Only)")
    void shouldAddSongToSetlistSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        CultoEntity culto = createAndSaveCultoEntity("Title", "Description long enough", LocalDateTime.now(), "Preacher");
        SongEntity song = createAndSaveSongEntity("Way Maker", "Leeland");

        AddSongRequest request = new AddSongRequest(song.getId(), 1);

        // ACT
        mockMvc.perform(post("/api/v1/cultos/{id}/songs", culto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isNoContent());

        // ASSERT DATABASE
        CultoEntity updated = jpaCultoRepository.findByIdWithSetlist(culto.getId()).orElseThrow();
        assertEquals(1, updated.getSetlist().size());
        assertEquals(song.getId(), updated.getSetlist().getFirst().getSong().getId());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to add song to setlist")
    void shouldReturnForbiddenForNonAdminAddSong() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        CultoEntity culto = createAndSaveCultoEntity("Title", "Description long enough", LocalDateTime.now(), "Preacher");
        SongEntity song = createAndSaveSongEntity("Song", "Artist");
        AddSongRequest request = new AddSongRequest(song.getId(), 1);

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/cultos/{id}/songs", culto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 Not Found when adding song to non-existent culto")
    void shouldReturnNotFoundWhenAddingSongToNonExistent() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        SongEntity song = createAndSaveSongEntity("Song", "Artist");
        AddSongRequest request = new AddSongRequest(song.getId(), 1);

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/cultos/{id}/songs", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should remove song from setlist successfully (Admin Only)")
    void shouldRemoveSongFromSetlistSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        CultoEntity culto = createAndSaveCultoEntity("Title", "Description long enough", LocalDateTime.now(), "Preacher");
        SongEntity song = createAndSaveSongEntity("Holy Forever", "Chris Tomlin");

        // Add song to setlist via database
        addSongToSetlist(culto, song, 1);

        // ACT
        mockMvc.perform(delete("/api/v1/cultos/{id}/songs/{songId}", culto.getId(), song.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isNoContent());

        // ASSERT DATABASE
        CultoEntity updated = jpaCultoRepository.findByIdWithSetlist(culto.getId()).orElseThrow();
        assertTrue(updated.getSetlist().isEmpty());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to remove song from setlist")
    void shouldReturnForbiddenForNonAdminRemoveSong() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        CultoEntity culto = createAndSaveCultoEntity("Title", "Description long enough", LocalDateTime.now(), "Preacher");
        SongEntity song = createAndSaveSongEntity("Song", "Artist");

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/cultos/{id}/songs/{songId}", culto.getId(), song.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should reorder setlist successfully (Admin Only)")
    void shouldReorderSetlistSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        CultoEntity culto = createAndSaveCultoEntity("Title", "Description long enough", LocalDateTime.now(), "Preacher");
        SongEntity song1 = createAndSaveSongEntity("Song 1", "Artist 1");
        SongEntity song2 = createAndSaveSongEntity("Song 2", "Artist 2");

        addSongToSetlist(culto, song1, 1);
        addSongToSetlist(culto, song2, 2);

        ReorderSetlistRequest request = new ReorderSetlistRequest(List.of(
                new SetListItemRequest(song1.getId(), 2),
                new SetListItemRequest(song2.getId(), 1)
        ));

        // ACT
        mockMvc.perform(patch("/api/v1/cultos/{id}/songs/reorder", culto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNoContent());

        // ASSERT DATABASE
        CultoEntity updated = jpaCultoRepository.findByIdWithSetlist(culto.getId()).orElseThrow();
        assertEquals(2, updated.getSetlist().size());
        
        // Find song1 and check its new position (should be 2)
        int pos1 = updated.getSetlist().stream().filter(s -> s.getSong().getId().equals(song1.getId())).findFirst().orElseThrow().getPosition();
        assertEquals(2, pos1);
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to reorder setlist")
    void shouldReturnForbiddenForNonAdminReorder() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        CultoEntity culto = createAndSaveCultoEntity("Title", "Description long enough", LocalDateTime.now(), "Preacher");
        ReorderSetlistRequest request = new ReorderSetlistRequest(List.of(
                new SetListItemRequest(UUID.randomUUID(), 1)
        ));

        // ACT & ASSERT
        mockMvc.perform(patch("/api/v1/cultos/{id}/songs/reorder", culto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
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

    private CultoEntity createAndSaveCultoEntity(String title, String description, LocalDateTime date, String preacher) {
        CultoEntity entity = new CultoEntity();
        entity.setId(UUID.randomUUID());
        entity.setTitle(title);
        entity.setDescription(description);
        entity.setDate(date);
        entity.setPreacherName(preacher);
        entity.setThumbnailUrl("http://storage.com/thumb.png");
        entity.setCreatedAt(LocalDateTime.now());
        return jpaCultoRepository.save(entity);
    }

    private SongEntity createAndSaveSongEntity(String title, String artist) {
        SongEntity entity = new SongEntity();
        entity.setId(UUID.randomUUID());
        entity.setTitle(title);
        entity.setArtist(artist);
        entity.setCreatedAt(LocalDateTime.now());
        return jpaSongRepository.save(entity);
    }

    private AlbumEntity createAndSaveAlbumEntity(String title, CultoEntity culto) {
        AlbumEntity entity = new AlbumEntity();
        entity.setId(UUID.randomUUID());
        entity.setTitle(title);
        entity.setDescription("Album description");
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCulto(culto);
        return jpaAlbumRepository.save(entity);
    }

    private void addSongToSetlist(CultoEntity culto, SongEntity song, int position) {
        CultoSetListId id = new CultoSetListId(culto.getId(), song.getId());
        CultoSetlistEntity item = new CultoSetlistEntity(id, culto, song, position);
        culto.getSetlist().add(item);
        jpaCultoRepository.save(culto);
    }
}
