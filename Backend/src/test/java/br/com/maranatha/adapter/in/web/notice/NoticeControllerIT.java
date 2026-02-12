package br.com.maranatha.adapter.in.web.notice;

import br.com.maranatha.adapter.in.web.notice.dto.CreateNoticeRequest;
import br.com.maranatha.adapter.in.web.notice.dto.UpdateNoticeRequest;
import br.com.maranatha.adapter.out.persistence.notice.NoticeEntity;
import br.com.maranatha.adapter.out.persistence.notice.SpringDataNoticeRepository;
import br.com.maranatha.adapter.out.persistence.user.SpringDataUserRepository;
import br.com.maranatha.adapter.out.persistence.user.UserEntity;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NoticeControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private SpringDataNoticeRepository jpaNoticeRepository;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private SpringDataUserRepository jpaUserRepository;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    @BeforeEach
    void setUp() {
        jpaNoticeRepository.deleteAll();
        jpaUserRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create a notice successfully with file (Admin Only)")
    void shouldCreateNoticeSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin User", "admin@test.com", UserRole.ADMIN);

        CreateNoticeRequest request = new CreateNoticeRequest(
                "New Church Notice",
                "Important announcement for all members",
                true
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "notice.jpg",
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
        mockMvc.perform(multipart("/api/v1/notices")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/notices/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value(request.title()));

        // ASSERT DATABASE
        var notices = jpaNoticeRepository.findAll();
        assertFalse(notices.isEmpty(), "Notice should be persisted");

        NoticeEntity saved = notices.getFirst();
        assertEquals(request.title(), saved.getTitle());
        assertEquals(request.content(), saved.getContent());
        assertTrue(saved.getIsHighlighted());
        assertNotNull(saved.getImageKey());
    }

    @Test
    @DisplayName("Should create a highlighted notice successfully")
    void shouldCreateHighlightedNotice() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@church.com", UserRole.ADMIN);

        CreateNoticeRequest request = new CreateNoticeRequest(
                "Highlighted Notice",
                "This is a featured announcement",
                true
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "highlight.png",
                "image/png",
                "highlight-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        // ACT
        mockMvc.perform(multipart("/api/v1/notices")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/notices/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value(request.title()));

        // ASSERT
        var notices = jpaNoticeRepository.findAll();
        assertEquals(1, notices.size());
        assertTrue(notices.getFirst().getIsHighlighted());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when creating notice with invalid data")
    void shouldReturnBadRequestWhenDataIsInvalid() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        CreateNoticeRequest invalidRequest = new CreateNoticeRequest(
                "", // Invalid: empty title
                "A",  // Invalid: too short
                null
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "file.jpg",
                "image/jpeg",
                "content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(invalidRequest)
        );

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/notices")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when no file is provided")
    void shouldReturnBadRequestWhenNoFileProvided() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        CreateNoticeRequest request = new CreateNoticeRequest(
                "Valid Title",
                "Valid content for notice",
                false
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        // ACT & ASSERT (no file attached)
        mockMvc.perform(multipart("/api/v1/notices")
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to create notice")
    void shouldReturnForbiddenForNonAdminCreate() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);

        CreateNoticeRequest request = new CreateNoticeRequest(
                "Title",
                "Content",
                false
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "file.jpg",
                "image/jpeg",
                "content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/notices")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== LIST TESTS ==========

    @Test
    @DisplayName("Should list all notices with pagination")
    void shouldListAllNoticesWithPagination() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        createAndSaveNoticeEntity(admin, "Notice 1", "Content 1", "photo1.jpg", false);
        createAndSaveNoticeEntity(admin, "Notice 2", "Content 2", "photo2.jpg", true);

        // ACT
        mockMvc.perform(get("/api/v1/notices")
                        .param("page", "0")
                        .param("size", "10"))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }


    @Test
    @DisplayName("Should list notices with custom page size")
    void shouldListNoticesWithCustomPageSize() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        createAndSaveNoticeEntity(admin, "Notice 1", "Content 1", "photo1.jpg", false);
        createAndSaveNoticeEntity(admin, "Notice 2", "Content 2", "photo2.jpg", false);
        createAndSaveNoticeEntity(admin, "Notice 3", "Content 3", "photo3.jpg", false);

        // ACT
        mockMvc.perform(get("/api/v1/notices")
                        .param("page", "0")
                        .param("size", "2"))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                // CORREÇÃO: Adicionado ".page" aos caminhos
                .andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.page.totalPages").value(2));
    }

    // ========== DELETE TESTS ==========

    @Test
    @DisplayName("Should delete notice successfully (Admin Only)")
    void shouldDeleteNoticeSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        NoticeEntity notice = createAndSaveNoticeEntity(admin, "To Delete", "This will be deleted", "delete.jpg", false);

        // ACT
        mockMvc.perform(delete("/api/v1/notices/{noticeId}", notice.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNoContent());

        // ASSERT DATABASE
        Optional<NoticeEntity> deleted = jpaNoticeRepository.findById(notice.getId());
        assertTrue(deleted.isEmpty(), "Notice should be deleted from DB");
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to delete notice")
    void shouldReturnForbiddenForNonAdminDelete() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);

        NoticeEntity notice = createAndSaveNoticeEntity(admin, "Protected Notice", "Cannot be deleted by member", "protected.jpg", false);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/notices/{noticeId}", notice.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());

        // ASSERT DATABASE (Check it wasn't deleted)
        assertTrue(jpaNoticeRepository.findById(notice.getId()).isPresent());
    }

    @Test
    @DisplayName("Should return 404 Not Found when deleting non-existent notice")
    void shouldReturnNotFoundWhenDeletingNonExistent() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        UUID nonExistentId = UUID.randomUUID();

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/notices/{noticeId}", nonExistentId)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    // ========== UPDATE TESTS ==========

    @Test
    @DisplayName("Should update notice successfully with new file (Admin Only)")
    void shouldUpdateNoticeWithNewFile() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        NoticeEntity notice = createAndSaveNoticeEntity(admin, "Old Title", "Old Content", "old.jpg", false);

        UpdateNoticeRequest updateRequest = new UpdateNoticeRequest(
                "Updated Title",
                "Updated content with more details",
                true
        );

        MockMultipartFile newFile = new MockMultipartFile(
                "file",
                "new-image.jpg",
                "image/jpeg",
                "new-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(updateRequest)
        );

        // ACT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/notices/{noticeId}", notice.getId())
                        .file(newFile)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.content").value("Updated content with more details"))
                .andExpect(jsonPath("$.highlighted").value(true));
    }

    @Test
    @DisplayName("Should update notice successfully without changing file")
    void shouldUpdateNoticeWithoutNewFile() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        NoticeEntity notice = createAndSaveNoticeEntity(admin, "Original Title", "Original Content", "original.jpg", false);

        String originalImageKey = notice.getImageKey();

        UpdateNoticeRequest updateRequest = new UpdateNoticeRequest(
                "Modified Title",
                "Modified content only",
                false
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(updateRequest)
        );

        // ACT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/notices/{noticeId}", notice.getId())
                        .file(requestPart) // Only request part, no file part
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Modified Title"))
                .andExpect(jsonPath("$.content").value("Modified content only"));

        // Verify image was NOT changed
        NoticeEntity updated = jpaNoticeRepository.findById(notice.getId()).orElseThrow();
        assertEquals(originalImageKey, updated.getImageKey());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when updating notice with invalid data")
    void shouldReturnBadRequestWhenUpdateDataIsInvalid() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        NoticeEntity notice = createAndSaveNoticeEntity(admin, "Valid Notice", "Valid Content", "valid.jpg", false);

        UpdateNoticeRequest invalidRequest = new UpdateNoticeRequest(
                "", // Invalid: empty
                "A", // Invalid: too short
                null
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(invalidRequest)
        );

        // ACT & ASSERT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/notices/{noticeId}", notice.getId())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to update notice")
    void shouldReturnForbiddenForNonAdminUpdate() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);

        NoticeEntity notice = createAndSaveNoticeEntity(admin, "Protected", "Cannot be updated by member", "protected.jpg", false);

        UpdateNoticeRequest updateRequest = new UpdateNoticeRequest(
                "Hacked Title",
                "Hacked content",
                true
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(updateRequest)
        );

        // ACT & ASSERT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/notices/{noticeId}", notice.getId())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when updating with invalid file type")
    void shouldReturnBadRequestWhenUpdateFileTypeInvalid() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        NoticeEntity notice = createAndSaveNoticeEntity(admin, "Notice", "Content", "photo.jpg", false);

        UpdateNoticeRequest updateRequest = new UpdateNoticeRequest(
                "Updated",
                "Updated content",
                false
        );

        MockMultipartFile invalidFile = new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                "pdf-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(updateRequest)
        );

        // ACT & ASSERT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/notices/{noticeId}", notice.getId())
                        .file(invalidFile)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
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
        user.setProfileImageKey("defaults/user-avatar.png");

        return userRepositoryPort.save(user);
    }

    private NoticeEntity createAndSaveNoticeEntity(User creator, String title, String content, String imageKey, boolean highlighted) {
        // Find the Entity version of the User to set as relation
        UserEntity creatorEntity = jpaUserRepository.findById(creator.getId()).orElseThrow();

        NoticeEntity notice = new NoticeEntity();
        notice.setId(UUID.randomUUID());
        notice.setTitle(title);
        notice.setContent(content);
        notice.setImageKey(imageKey);
        notice.setIsHighlighted(highlighted);
        notice.setCreatedBy(creatorEntity); // Set the Entity, not the ID or Domain object
        notice.setCreatedAt(LocalDateTime.now());
        notice.setUpdatedAt(LocalDateTime.now());

        return jpaNoticeRepository.save(notice);
    }
}