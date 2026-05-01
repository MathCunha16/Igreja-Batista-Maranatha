package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.user.dto.CreateUserRequest;
import br.com.maranatha.adapter.in.web.user.dto.UpdateUserRequest;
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
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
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
        CreateUserRequest request = new CreateUserRequest(
                "Matheus Dev",
                "matheus@gmail.com",
                "Password123"
        );

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.profileImageUrl", containsString("defaults/user-avatar.png")));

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
        CreateUserRequest invalidRequest = new CreateUserRequest(
                "",
                "invalid-email",
                "123"
        );

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 409 Conflict if the e-mail already exists")
    void shouldReturnAConflictStatusCode() throws Exception {
        createAndSaveUser("Existing User", "email@proton.com");

        CreateUserRequest request = new CreateUserRequest(
                "New User",
                "email@proton.com",
                "Password123"
        );

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should return summary of the authenticated user")
    void shouldGetAuthenticatedUserSummary() throws Exception {
        User savedUser = createAndSaveUser("Matheus Dev", "doesnotmatter@email.com");

        mockMvc.perform(get("/api/v1/users/me")
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId().toString()))
                .andExpect(jsonPath("$.fullName").value("Matheus Dev"))
                .andExpect(jsonPath("$.role").value("MEMBER"))
                .andExpect(jsonPath("$.profileImageUrl", containsString("defaults/user-avatar.png")));
    }

    @Test
    @DisplayName("Should throw 401 Unauthorized when request has no token")
    void shouldReturnUnauthorizedWhenNoToken() throws Exception {
        mockMvc.perform(get("/api/v1/users/me").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 404 when token subject is a valid UUID but user does not exist")
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        String nonExistentId = UUID.randomUUID().toString();

        mockMvc.perform(get("/api/v1/users/me")
                        .with(jwt().jwt(builder -> builder.subject(nonExistentId))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should upload user photo successfully")
    void shouldUploadUserPhotoSuccessfully() throws Exception {
        User savedUser = createAndSaveUser("Matheus User", "ilovejava@gmail.com");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "profilePicture.jpg",
                "image/jpeg",
                "content".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", savedUser.getId())
                        .file(file)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profilePictureUrl").value(containsString("http")));
    }

    @Test
    @DisplayName("Should return 400 Bad Request when uploading an empty file")
    void shouldReturnBadRequestWhenFileIsEmpty() throws Exception {
        User savedUser = createAndSaveUser("Matheus Empty", "empty@email.com");

        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.jpg",
                "image/jpeg",
                new byte[0]
        );

        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", savedUser.getId())
                        .file(emptyFile)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when trying to upload photo for another user")
    void shouldReturnForbiddenWhenUploadingForAnotherUser() throws Exception {
        User victimUser = createAndSaveUser("victim", "victim@email.com");
        String attackerId = UUID.randomUUID().toString();

        MockMultipartFile file = new MockMultipartFile("file", "hacked.jpg", "image/jpeg", "bytes".getBytes());

        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", victimUser.getId())
                        .file(file)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(jwt().jwt(builder -> builder.subject(attackerId))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when no file is provided in upload")
    void shouldReturnBadRequestWhenNoFileProvided() throws Exception {
        User savedUser = createAndSaveUser("No Filer Guy", "nofile@gmail.com");

        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", savedUser.getId())
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when file type is not allowed")
    void shouldReturnBadRequestWhenFileTypeInvalid() throws Exception {
        User savedUser = createAndSaveUser("User Who Loves GIF", "gif@email.com");

        MockMultipartFile invalidFile = new MockMultipartFile(
                "file",
                "doc.gif",
                "application/gif",
                "bytes".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", savedUser.getId())
                        .file(invalidFile)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when file size exceeds maximum allowed size")
    void shouldReturnBadRequestWhenFileSizeExceedsLimit() throws Exception {
        User savedUser = createAndSaveUser("User With Large File", "largefile@email.com");
        byte[] largeContent = new byte[6 * 1024 * 1024];
        MockMultipartFile largeFile = new MockMultipartFile(
                "file",
                "large-image.jpg",
                "image/jpeg",
                largeContent
        );

        mockMvc.perform(multipart("/api/v1/users/{userId}/photo", savedUser.getId())
                        .file(largeFile)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(containsString("File size exceeds")));
    }

    @Test
    @DisplayName("Should return a paginated list of users when searching by name (Admin Only)")
    void shouldSearchUsersByNameSuccessfully() throws Exception {
        String uniquePrefix = "SearchTarget";

        createAndSaveUser(uniquePrefix + " Admin", "target.admin@maranatha.com", UserRole.ADMIN);
        createAndSaveUser("Lucas Member", "lucas.target@email.com", UserRole.MEMBER);
        createAndSaveUser(uniquePrefix + " User", "target.user@email.com", UserRole.MEMBER);

        mockMvc.perform(get("/api/v1/users/search")
                        .param("query", uniquePrefix)
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt().jwt(builder -> builder.claim("scope", "ADMIN"))))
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
        createAndSaveUser("User One", "one@email.com", UserRole.MEMBER);
        createAndSaveUser("User Two", "two@email.com", UserRole.MEMBER);

        mockMvc.perform(get("/api/v1/users/search")
                        .with(jwt().jwt(builder -> builder.claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(greaterThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("Should return empty page when no user matches the search query")
    void shouldReturnEmptyPageWhenNoMatch() throws Exception {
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
        User member = createAndSaveUser("Member User", "member.search@email.com", UserRole.MEMBER);

        mockMvc.perform(get("/api/v1/users/search")
                        .param("query", "Matheus")
                        .with(jwt().jwt(builder -> builder.subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when searching without token")
    void shouldReturnUnauthorizedWhenSearchingWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/users/search")
                        .param("query", "Matheus")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return all users paginated for admin")
    void shouldReturnAllUsersPaginatedForAdmin() throws Exception {
        createAndSaveUser("All Users Admin", "all.admin@email.com", UserRole.ADMIN);
        createAndSaveUser("All Users Member", "all.member@email.com", UserRole.MEMBER);

        mockMvc.perform(get("/api/v1/users")
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt().jwt(builder -> builder.claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page.totalElements").value(greaterThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin user tries to list all users")
    void shouldReturnForbiddenWhenNonAdminListsAllUsers() throws Exception {
        User member = createAndSaveUser("Member User List", "member.list@email.com", UserRole.MEMBER);

        mockMvc.perform(get("/api/v1/users")
                        .with(jwt().jwt(builder -> builder.subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return public user summary by id")
    void shouldReturnPublicUserSummaryById() throws Exception {
        User savedUser = createAndSaveUser("Public User", "public.user@email.com");

        mockMvc.perform(get("/api/v1/users/{userId}", savedUser.getId())
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId().toString()))
                .andExpect(jsonPath("$.fullName").value("Public User"))
                .andExpect(jsonPath("$.profileImageUrl", containsString("defaults/user-avatar.png")));
    }

    @Test
    @DisplayName("Should return 404 when public user summary id does not exist")
    void shouldReturnNotFoundWhenPublicUserSummaryIdDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/v1/users/{userId}", UUID.randomUUID())
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return detailed user data by id for admin")
    void shouldReturnDetailedUserDataByIdForAdmin() throws Exception {
        User savedUser = createAndSaveUser("Detail User", "detail.user@email.com");
        savedUser.setCpf("12345678901");
        userRepositoryPort.save(savedUser);

        mockMvc.perform(get("/api/v1/users/details/{userId}", savedUser.getId())
                        .with(jwt().jwt(builder -> builder.subject(UUID.randomUUID().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId().toString()))
                .andExpect(jsonPath("$.fullName").value("Detail User"))
                .andExpect(jsonPath("$.cpf").value("***.***.789-**"));
    }

    @Test
    @DisplayName("Should return detailed user data when authenticated user requests own data")
    void shouldReturnDetailedUserDataWhenAuthenticatedUserRequestsOwnData() throws Exception {
        User savedUser = createAndSaveUser("Own Detail User", "own.detail@email.com");
        savedUser.setCpf("12345678901");
        userRepositoryPort.save(savedUser);

        mockMvc.perform(get("/api/v1/users/details/{userId}", savedUser.getId())
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId().toString()))
                .andExpect(jsonPath("$.fullName").value("Own Detail User"))
                .andExpect(jsonPath("$.cpf").value("***.***.789-**"));
    }

    @Test
    @DisplayName("Should return 403 when non-admin requests detailed user data by id from another user")
    void shouldReturnForbiddenWhenNonAdminRequestsDetailedUserDataByIdFromAnotherUser() throws Exception {
        User savedUser = createAndSaveUser("Detail Forbidden", "detail.forbidden@email.com");
        User member = createAndSaveUser("Member Detail", "member.detail@email.com", UserRole.MEMBER);

        mockMvc.perform(get("/api/v1/users/details/{userId}", savedUser.getId())
                        .with(jwt().jwt(builder -> builder.subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should update authenticated user successfully")
    void shouldUpdateAuthenticatedUserSuccessfully() throws Exception {
        User savedUser = createAndSaveUser("Old Name", "old.update@email.com");
        UpdateUserRequest request = new UpdateUserRequest(
                "New Name",
                "new.update@email.com",
                "NewPassword123",
                "11987654321",
                "39053344705"
        );

        mockMvc.perform(patch("/api/v1/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId().toString()))
                .andExpect(jsonPath("$.fullName").value("New Name"))
                .andExpect(jsonPath("$.email").value("new.update@email.com"))
                .andExpect(jsonPath("$.phone").value("11987654321"))
                .andExpect(jsonPath("$.cpf").value("***.***.447-**"));

        User updatedUser = userRepositoryPort.findById(savedUser.getId()).orElseThrow();
        assertEquals("New Name", updatedUser.getFullName());
        assertEquals("new.update@email.com", updatedUser.getEmail());
        assertEquals("11987654321", updatedUser.getPhone());
        assertEquals("39053344705", updatedUser.getCpf());
        assertTrue(passwordEncoderPort.matches("NewPassword123", updatedUser.getHashedPassword()));
    }

    @Test
    @DisplayName("Should return 400 when update request is invalid")
    void shouldReturnBadRequestWhenUpdateRequestIsInvalid() throws Exception {
        User savedUser = createAndSaveUser("Invalid Update", "invalid.update@email.com");
        UpdateUserRequest request = new UpdateUserRequest(
                "No",
                "invalid-email",
                "123",
                "123",
                "invalid-cpf"
        );

        mockMvc.perform(patch("/api/v1/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder.subject(savedUser.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 409 when updating with an email already in use")
    void shouldReturnConflictWhenUpdatingWithAnEmailAlreadyInUse() throws Exception {
        User targetUser = createAndSaveUser("Target User", "target.update@email.com");
        createAndSaveUser("Existing User", "existing.update@email.com");

        UpdateUserRequest request = new UpdateUserRequest(
                null,
                "existing.update@email.com",
                null,
                null,
                null
        );

        mockMvc.perform(patch("/api/v1/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder.subject(targetUser.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should return 401 when updating user without token")
    void shouldReturnUnauthorizedWhenUpdatingUserWithoutToken() throws Exception {
        UpdateUserRequest request = new UpdateUserRequest(
                "New Name",
                "new.update@email.com",
                null,
                null,
                null
        );

        mockMvc.perform(patch("/api/v1/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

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
