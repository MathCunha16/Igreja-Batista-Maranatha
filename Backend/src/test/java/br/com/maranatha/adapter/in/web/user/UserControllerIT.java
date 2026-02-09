package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.user.dto.CreateUserRequest;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    @Test
    @DisplayName("Should create a user successfully and persist in database")
    void shouldCreateUser() throws Exception {
        // ARRANGE
        CreateUserRequest request = new CreateUserRequest(
                "Matheus Dev",
                "matheus@gmail.com",
                "Password123"
        );

        // ACT
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))

                // ASSERT HTTP (Verifies if API answers correctly)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.profileImageKey", containsString("defaults/user-avatar.png")));

        // ASSERT DATABASE
        Optional<User> savedUserOpt = userRepositoryPort.findByEmail(request.email());

        assertTrue(savedUserOpt.isPresent(), "User should be persisted in container database");
        User user = savedUserOpt.get();
        assertEquals(request.fullName(), user.getFullName());
        assertEquals(request.email(), user.getEmail());
        assertEquals("defaults/user-avatar.png", user.getProfileImageKey());
        assertNotEquals(request.password(), user.getHashedPassword());
        assertTrue(passwordEncoderPort.matches(request.password(), user.getHashedPassword()));

    }

    @Test
    @DisplayName("Should return 400 Bad Request when creating user with invalid data")
    void shouldReturnBadRequestWhenDataIsInvalid() throws Exception {
        // ARRANGE
        CreateUserRequest invalidRequest = new CreateUserRequest(
                "",
                "invalid-email",
                "123"
        );

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 409 Conflict if the e-mail already exists")
    void shouldReturnAConflictStatusCode () throws Exception{
        // ARRANGE
        createAndSaveUser("Existing User", "email@proton.com");

        CreateUserRequest request = new CreateUserRequest(
                "New User",
                "email@proton.com",
                "Password123"
        );

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());


    }

    @Test
    @DisplayName("Should return summary of the authenticated user")
    void shouldGetAuthenticatedUserSummary() throws Exception {
        // ARRANGE
        User savedUser = createAndSaveUser("Matheus Dev", "doesnotmatter@email.com");

        // ACT
        mockMvc.perform(get("/api/v1/users/me")
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId().toString()))
                .andExpect(jsonPath("$.fullName").value("Matheus Dev"))
                .andExpect(jsonPath("$.role").value("MEMBER"))
                .andExpect(jsonPath("$.profileImageKey", containsString("defaults/user-avatar.png")));
    }

    @Test
    @DisplayName("Should throw 401 Unauthorized when request has no token")
    void shouldReturnUnauthorizedWhenNoToken() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/users/me").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 404 when token subject is a valid UUID but user does not exist")
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        // ARRANGE
        String nonExistentId = UUID.randomUUID().toString();

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/users/me")
                        .with(jwt().jwt(builder -> builder.subject(nonExistentId))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should upload user photo successfully")
    void shouldUploadUserPhotoSuccessfully() throws Exception {
        // ARRANGE
        User savedUser = createAndSaveUser("Matheus User", "ilovejava@gmail.com");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "profilePicture.jpg",
                "image/jpeg",
                "content".getBytes()
        );

        // ACT
        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", savedUser.getId())
                        .file(file)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        }) // Forces patch
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profilePictureUrl").value(containsString("http")));
    }

    @Test
    @DisplayName("Should return 400 Bad Request when uploading an empty file")
    void shouldReturnBadRequestWhenFileIsEmpty() throws Exception {
        // ARRANGE
        User savedUser = createAndSaveUser("Matheus Empty", "empty@email.com");

        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.jpg",
                "image/jpeg",
                new byte[0] // <--- 0 bytes
        );

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", savedUser.getId())
                        .file(emptyFile)
                        .with(request -> { request.setMethod("PATCH"); return request; })
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when trying to upload photo for another user")
    void shouldReturnForbiddenWhenUploadingForAnotherUser() throws Exception {
        // ARRANGE
        User victimUser = createAndSaveUser("victim", "victim@email.com");
        String attackerId = UUID.randomUUID().toString(); // Hacker

        MockMultipartFile file = new MockMultipartFile("file", "hacked.jpg", "image/jpeg", "bytes".getBytes());

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", victimUser.getId())
                        .file(file)
                        .with(request -> { request.setMethod("PATCH"); return request; })
                        .with(jwt().jwt(builder -> builder.subject(attackerId)))) // Different token
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when no file is provided in upload")
    void shouldReturnBadRequestWhenNoFileProvided() throws Exception {
        // ARRANGE
        User savedUser = createAndSaveUser("No Filer Guy", "nofile@gmail.com");

        // ACT & ASSERT (Without .file())
        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", savedUser.getId())
                        .with(request -> { request.setMethod("PATCH"); return request; })
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when file type is not allowed")
    void shouldReturnBadRequestWhenFileTypeInvalid() throws Exception {
        // ARRANGE
        User savedUser = createAndSaveUser("User Who Loves GIF", "gif@email.com");

        MockMultipartFile invalidFile = new MockMultipartFile(
                "file",
                "doc.gif",
                "application/gif",
                "bytes".getBytes()
        );

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", savedUser.getId())
                        .file(invalidFile)
                        .with(request -> { request.setMethod("PATCH"); return request; })
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when file size exceeds maximum allowed size")
    void shouldReturnBadRequestWhenFileSizeExceedsLimit() throws Exception {
        // ARRANGE
        User savedUser = createAndSaveUser("User With Large File", "largefile@email.com");

        // Create a file larger than 5MB (5MB = 5 * 1024 * 1024 bytes)
        byte[] largeContent = new byte[6 * 1024 * 1024]; // 6MB
        MockMultipartFile largeFile = new MockMultipartFile(
                "file",
                "large-image.jpg",
                "image/jpeg",
                largeContent
        );

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", savedUser.getId())
                        .file(largeFile)
                        .with(request -> { request.setMethod("PATCH"); return request; })
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("File size exceeds")));

    }

    @Test
    @DisplayName("Should return a paginated list of users when searching by name (Admin Only)")
    void shouldSearchUsersByNameSuccessfully() throws Exception {
        // ARRANGE
        String uniquePrefix = "SearchTarget";

        createAndSaveUser(uniquePrefix + " Admin", "target.admin@maranatha.com", UserRole.ADMIN);
        createAndSaveUser("Lucas Member", "lucas.target@email.com", UserRole.MEMBER);
        createAndSaveUser(uniquePrefix + " User", "target.user@email.com", UserRole.MEMBER);

        // ACT
        mockMvc.perform(get("/api/v1/users/search")
                        .param("query", uniquePrefix)
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt().jwt(builder -> builder.claim("scope", "ADMIN"))))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].fullName", containsString(uniquePrefix)))
                .andExpect(jsonPath("$.content[1].fullName", containsString(uniquePrefix)))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("Should return all users when search query is empty (Admin Only)")
    void shouldReturnAllUsersWhenQueryIsEmpty() throws Exception {
        // ARRANGE
        createAndSaveUser("User One", "one@email.com", UserRole.MEMBER);
        createAndSaveUser("User Two", "two@email.com", UserRole.MEMBER);

        // ACT
        mockMvc.perform(get("/api/v1/users/search")
                        // Sem query param
                        .with(jwt().jwt(builder -> builder.claim("scope", "ADMIN"))))

                // ASSERT
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("Should return empty page when no user matches the search query")
    void shouldReturnEmptyPageWhenNoMatch() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/users/search")
                        .param("query", "XyzNonExistentUniqueName123")
                        .with(jwt().jwt(builder -> builder.claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin user tries to search")
    void shouldReturnForbiddenWhenNonAdminSearches() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member User", "member.search@email.com", UserRole.MEMBER);

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/users/search")
                        .param("query", "Matheus")
                        .with(jwt().jwt(builder -> builder.subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when searching without token")
    void shouldReturnUnauthorizedWhenSearchingWithoutToken() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/users/search")
                        .param("query", "Matheus")
                        .contentType(MediaType.APPLICATION_JSON)) // No JWT provided
                .andExpect(status().isUnauthorized());
    }

    // Helper Methods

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

    private User createAndSaveUser(String name, String email) {
        return createAndSaveUser(name, email, UserRole.MEMBER);
    }

}