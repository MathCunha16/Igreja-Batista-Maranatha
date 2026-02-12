package br.com.maranatha.adapter.in.web.ministry;

import br.com.maranatha.adapter.in.web.ministry.dto.*;
import br.com.maranatha.adapter.out.persistence.ministry.MinistryEntity;
import br.com.maranatha.adapter.out.persistence.ministry.MinistryMemberEntity;
import br.com.maranatha.adapter.out.persistence.ministry.MinistryMemberId;
import br.com.maranatha.adapter.out.persistence.ministry.SpringDataMinistryRepository;
import br.com.maranatha.adapter.out.persistence.user.SpringDataUserRepository;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.MinistryRole;
import br.com.maranatha.domain.model.enums.UserRole;
import br.com.maranatha.infrastructure.BaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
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

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MinistryControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private SpringDataMinistryRepository jpaMinistryRepository;

    @Autowired
    private SpringDataUserRepository jpaUserRepository;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    @BeforeEach
    void setUp() {
        jpaMinistryRepository.deleteAll();
        jpaUserRepository.deleteAll();
    }

    // ========== CREATE TESTS ==========

    @Test
    @DisplayName("Should create a ministry successfully with file (Admin Only)")
    void shouldCreateMinistrySuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin User", "admin@test.com", UserRole.ADMIN);
        User leader = createAndSaveUser("Leader User", "leader@test.com", UserRole.MEMBER);

        CreateMinistryRequest request = new CreateMinistryRequest(
                "Worship Ministry",
                "Ministry responsible for praise and worship",
                leader.getId()
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "ministry.jpg",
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
        mockMvc.perform(multipart("/api/v1/ministries")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/ministries/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value(request.name()));

        // ASSERT DATABASE
        var ministries = jpaMinistryRepository.findAll();
        assertFalse(ministries.isEmpty(), "Ministry should be persisted");

        MinistryEntity saved = ministries.getFirst();
        assertEquals(request.name(), saved.getName());
        assertEquals(request.description(), saved.getDescription());
        assertEquals(leader.getId(), saved.getLeaderId());
        assertNotNull(saved.getImageKey());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when creating ministry with invalid data")
    void shouldReturnBadRequestWhenDataIsInvalid() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        CreateMinistryRequest invalidRequest = new CreateMinistryRequest(
                "AB", // Invalid: too short (min 3)
                "Shor", // Invalid: too short (min 5)
                null // Invalid: leaderId is @NotNull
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
        mockMvc.perform(multipart("/api/v1/ministries")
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
        User leader = createAndSaveUser("Leader", "leader@test.com", UserRole.MEMBER);

        CreateMinistryRequest request = new CreateMinistryRequest(
                "Valid Ministry",
                "Valid description for ministry",
                leader.getId()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        // ACT & ASSERT (no file attached)
        mockMvc.perform(multipart("/api/v1/ministries")
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to create ministry")
    void shouldReturnForbiddenForNonAdminCreate() throws Exception {
        // ARRANGE
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);

        CreateMinistryRequest request = new CreateMinistryRequest(
                "Ministry Name",
                "Ministry description content",
                member.getId()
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
        mockMvc.perform(multipart("/api/v1/ministries")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== DELETE TESTS ==========

    @Test
    @DisplayName("Should delete a ministry successfully (Admin Only)")
    void shouldDeleteMinistrySuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        MinistryEntity ministry = createAndSaveMinistryEntity("Ministry to Delete", "Description", admin.getId(), "photo.jpg");

        // ACT
        mockMvc.perform(delete("/api/v1/ministries/{ministryId}", ministry.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isNoContent());

        // ASSERT DATABASE
        assertFalse(jpaMinistryRepository.existsById(ministry.getId()), "Ministry should be deleted");
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to delete ministry")
    void shouldReturnForbiddenForNonAdminDelete() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Ministry", "Description", admin.getId(), "photo.jpg");

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/ministries/{ministryId}", ministry.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 Not Found when deleting non-existent ministry")
    void shouldReturnNotFoundWhenDeletingNonExistentMinistry() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/ministries/{ministryId}", UUID.randomUUID())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    // ========== GET BY ID TESTS ==========

    @Test
    @DisplayName("Should get ministry by ID successfully")
    void shouldGetMinistryByIdSuccessfully() throws Exception {
        // ARRANGE
        User leader = createAndSaveUser("Leader", "leader@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Kids Ministry", "Taking care of the children", leader.getId(), "kids.jpg");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/ministries/{ministryId}", ministry.getId())
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ministry.getId().toString()))
                .andExpect(jsonPath("$.name").value("Kids Ministry"))
                .andExpect(jsonPath("$.description").value("Taking care of the children"))
                .andExpect(jsonPath("$.leaderId").value(leader.getId().toString()));
    }

    @Test
    @DisplayName("Should return 404 Not Found when getting non-existent ministry")
    void shouldReturnNotFoundWhenGettingNonExistentMinistry() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/ministries/{ministryId}", UUID.randomUUID())
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    // ========== LIST ALL TESTS ==========

    @Test
    @DisplayName("Should list all ministries with pagination")
    void shouldListAllMinistriesWithPagination() throws Exception {
        // ARRANGE
        User leader = createAndSaveUser("Leader", "leader@test.com", UserRole.MEMBER);

        createAndSaveMinistryEntity("Ministry of praise", "Praise and worship", leader.getId(), "praise.jpg");
        createAndSaveMinistryEntity("Kids Ministry", "Children and teenagers", leader.getId(), "kids.jpg");
        createAndSaveMinistryEntity("Youth Ministry", "Youth and young adults", leader.getId(), "youth.jpg");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/ministries")
                        .param("page", "0")
                        .param("size", "2")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.page.totalPages").value(2));
    }

    @Test
    @DisplayName("Should return empty page when no ministries exist")
    void shouldReturnEmptyPageWhenNoMinistries() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/ministries")
                        .param("page", "0")
                        .param("size", "10")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    // ========== LIST MY MINISTRIES TESTS ==========

    @Test
    @DisplayName("Should list ministries of the authenticated user")
    void shouldListMyMinistries() throws Exception {
        // ARRANGE
        User user = createAndSaveUser("Member User", "member@test.com", UserRole.MEMBER);
        User otherUser = createAndSaveUser("Other User", "other@test.com", UserRole.MEMBER);

        MinistryEntity ministry1 = createAndSaveMinistryEntity("Praise", "Description", user.getId(), "louvor.jpg");
        MinistryEntity ministry2 = createAndSaveMinistryEntity("Kids", "Description", otherUser.getId(), "kids.jpg");

        // Add user as member of ministry1
        addMemberToMinistry(ministry1, user.getId(), MinistryRole.MINISTRY_MEMBER);
        // Add otherUser as member of ministry2 (user is NOT a member)
        addMemberToMinistry(ministry2, otherUser.getId(), MinistryRole.MINISTRY_MEMBER);

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/ministries/my-ministries")
                        .with(jwt().jwt(builder -> builder.subject(user.getId().toString())))
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name").value("Praise"));
    }

    @Test
    @DisplayName("Should return empty page when user has no ministries")
    void shouldReturnEmptyPageWhenUserHasNoMinistries() throws Exception {
        // ARRANGE
        User user = createAndSaveUser("Lonely User", "lonely@test.com", UserRole.MEMBER);

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/ministries/my-ministries")
                        .with(jwt().jwt(builder -> builder.subject(user.getId().toString())))
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    // ========== LIST MEMBERS TESTS ==========

    @Test
    @DisplayName("Should list ministry members with pagination")
    void shouldListMinistryMembersWithPagination() throws Exception {
        // ARRANGE
        User leader = createAndSaveUser("Leader", "leader@test.com", UserRole.MEMBER);
        User member1 = createAndSaveUser("Member 1", "member1@test.com", UserRole.MEMBER);
        User member2 = createAndSaveUser("Member 2", "member2@test.com", UserRole.MEMBER);

        MinistryEntity ministry = createAndSaveMinistryEntity("Praise", "Description", leader.getId(), "photo.jpg");

        addMemberToMinistry(ministry, leader.getId(), MinistryRole.MINISTRY_LEADER);
        addMemberToMinistry(ministry, member1.getId(), MinistryRole.MINISTRY_MEMBER);
        addMemberToMinistry(ministry, member2.getId(), MinistryRole.MINISTRY_MEMBER);

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/ministries/{ministryId}/members", ministry.getId())
                        .with(jwt())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)))
                .andExpect(jsonPath("$.page.totalElements").value(3));
    }

    @Test
    @DisplayName("Should return empty members page for ministry with no members")
    void shouldReturnEmptyMembersPage() throws Exception {
        // ARRANGE
        User leader = createAndSaveUser("Leader", "leader@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Empty Ministry", "No members", leader.getId(), "photo.jpg");

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/ministries/{ministryId}/members", ministry.getId())
                        .with(jwt())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    // ========== UPDATE TESTS ==========

    @Test
    @DisplayName("Should update a ministry successfully (Admin Only)")
    void shouldUpdateMinistrySuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User newLeader = createAndSaveUser("New Leader", "newleader@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Old Name", "Old Description", admin.getId(), "old.jpg");

        UpdateMinistryRequest request = new UpdateMinistryRequest(
                "New Ministry Name",
                "Updated description for the ministry",
                newLeader.getId()
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "new-photo.jpg",
                "image/jpeg",
                "new-image-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        // ACT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/ministries/{ministryId}", ministry.getId())
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Ministry Name"))
                .andExpect(jsonPath("$.description").value("Updated description for the ministry"))
                .andExpect(jsonPath("$.leaderId").value(newLeader.getId().toString()));
    }

    @Test
    @DisplayName("Should update ministry without file successfully (Admin Only)")
    void shouldUpdateMinistryWithoutFileSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        MinistryEntity ministry = createAndSaveMinistryEntity("Original Name", "Original Desc", admin.getId(), "original.jpg");

        UpdateMinistryRequest request = new UpdateMinistryRequest(
                "Updated Name Only",
                null,
                null
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        // ACT & ASSERT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/ministries/{ministryId}", ministry.getId())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name Only"));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to update ministry")
    void shouldReturnForbiddenForNonAdminUpdate() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Ministry", "Description", admin.getId(), "photo.jpg");

        UpdateMinistryRequest request = new UpdateMinistryRequest("Hacked Name", null, null);

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        // ACT & ASSERT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/ministries/{ministryId}", ministry.getId())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 Not Found when updating non-existent ministry")
    void shouldReturnNotFoundWhenUpdatingNonExistentMinistry() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);

        UpdateMinistryRequest request = new UpdateMinistryRequest("Name", null, null);

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        // ACT & ASSERT
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/ministries/{ministryId}", UUID.randomUUID())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    // ========== ADD MEMBERS TESTS ==========

    @Test
    @DisplayName("Should add members to ministry successfully (Admin)")
    void shouldAddMembersSuccessfullyAsAdmin() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User newMember1 = createAndSaveUser("New Member 1", "new1@test.com", UserRole.MEMBER);
        User newMember2 = createAndSaveUser("New Member 2", "new2@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Praise", "Description", admin.getId(), "photo.jpg");

        AddMembersRequest request = new AddMembersRequest(
                List.of(
                        new MemberRequestItem(newMember1.getId(), MinistryRole.MINISTRY_MEMBER),
                        new MemberRequestItem(newMember2.getId(), MinistryRole.MINISTRY_MEMBER)
                )
        );

        // ACT
        mockMvc.perform(post("/api/v1/ministries/{ministryId}/members", ministry.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ministry.getId().toString()))
                .andExpect(jsonPath("$.members", hasSize(2)));

        // ASSERT DATABASE
        MinistryEntity savedMinistry = jpaMinistryRepository.findByIdWithMembers(ministry.getId()).orElseThrow();
        assertEquals(2, savedMinistry.getMembers().size());
    }

    @Test
    @DisplayName("Should add members to ministry successfully as Ministry Leader")
    void shouldAddMembersSuccessfullyAsLeader() throws Exception {
        // ARRANGE
        User leader = createAndSaveUser("Leader", "leader@test.com", UserRole.MEMBER);
        User newMember = createAndSaveUser("New Member", "new@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Praise", "Description", leader.getId(), "photo.jpg");
        addMemberToMinistry(ministry, leader.getId(), MinistryRole.MINISTRY_LEADER);

        AddMembersRequest request = new AddMembersRequest(
                List.of(new MemberRequestItem(newMember.getId(), MinistryRole.MINISTRY_MEMBER))
        );

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/ministries/{ministryId}/members", ministry.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(leader.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ministry.getId().toString()))
                .andExpect(jsonPath("$.members", hasSize(2)));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin non-leader tries to add members")
    void shouldReturnForbiddenForNonAdminNonLeaderAddMembers() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User regularMember = createAndSaveUser("Regular", "regular@test.com", UserRole.MEMBER);
        User newMember = createAndSaveUser("New", "new@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Praise", "Description", admin.getId(), "photo.jpg");

        AddMembersRequest request = new AddMembersRequest(
                List.of(new MemberRequestItem(newMember.getId(), MinistryRole.MINISTRY_MEMBER))
        );

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/ministries/{ministryId}/members", ministry.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(regularMember.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when adding members with empty list")
    void shouldReturnBadRequestWhenAddMembersWithEmptyList() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        MinistryEntity ministry = createAndSaveMinistryEntity("Praise", "Description", admin.getId(), "photo.jpg");

        AddMembersRequest request = new AddMembersRequest(List.of());

        // ACT & ASSERT
        mockMvc.perform(post("/api/v1/ministries/{ministryId}/members", ministry.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    // ========== REMOVE MEMBERS TESTS ==========

    @Test
    @DisplayName("Should remove members from ministry successfully (Admin)")
    void shouldRemoveMembersSuccessfullyAsAdmin() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User member1 = createAndSaveUser("Member 1", "member1@test.com", UserRole.MEMBER);
        User member2 = createAndSaveUser("Member 2", "member2@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Praise", "Description", admin.getId(), "photo.jpg");

        addMemberToMinistry(ministry, member1.getId(), MinistryRole.MINISTRY_MEMBER);
        addMemberToMinistry(ministry, member2.getId(), MinistryRole.MINISTRY_MEMBER);

        RemoveMembersRequest request = new RemoveMembersRequest(List.of(member1.getId()));

        // ACT
        mockMvc.perform(delete("/api/v1/ministries/{ministryId}/members", ministry.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isNoContent());

        // ASSERT DATABASE — use findAll with @EntityGraph to avoid LazyInitializationException
        MinistryEntity savedMinistry = jpaMinistryRepository.findByIdWithMembers(ministry.getId()).orElseThrow();
        assertEquals(1, savedMinistry.getMembers().size());
        assertEquals(member2.getId(), savedMinistry.getMembers().getFirst().getUserId());
    }

    @Test
    @DisplayName("Should remove members successfully as Ministry Leader")
    void shouldRemoveMembersSuccessfullyAsLeader() throws Exception {
        // ARRANGE
        User leader = createAndSaveUser("Leader", "leader@test.com", UserRole.MEMBER);
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Praise", "Description", leader.getId(), "photo.jpg");

        addMemberToMinistry(ministry, leader.getId(), MinistryRole.MINISTRY_LEADER);
        addMemberToMinistry(ministry, member.getId(), MinistryRole.MINISTRY_MEMBER);

        RemoveMembersRequest request = new RemoveMembersRequest(List.of(member.getId()));

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/ministries/{ministryId}/members", ministry.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(leader.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin non-leader tries to remove members")
    void shouldReturnForbiddenForNonAdminNonLeaderRemoveMembers() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User regularMember = createAndSaveUser("Regular", "regular@test.com", UserRole.MEMBER);
        User memberToRemove = createAndSaveUser("ToRemove", "remove@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Praise", "Description", admin.getId(), "photo.jpg");

        addMemberToMinistry(ministry, memberToRemove.getId(), MinistryRole.MINISTRY_MEMBER);

        RemoveMembersRequest request = new RemoveMembersRequest(List.of(memberToRemove.getId()));

        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/ministries/{ministryId}/members", ministry.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(regularMember.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    // ========== UPDATE MEMBER ROLE TESTS ==========

    @Test
    @DisplayName("Should update member role successfully")
    void shouldUpdateMemberRoleSuccessfully() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Praise", "Description", admin.getId(), "photo.jpg");

        addMemberToMinistry(ministry, admin.getId(), MinistryRole.MINISTRY_LEADER);
        addMemberToMinistry(ministry, member.getId(), MinistryRole.MINISTRY_MEMBER);

        UpdateMemberRoleRequest request = new UpdateMemberRoleRequest(MinistryRole.MINISTRY_LEADER);

        // ACT
        mockMvc.perform(patch("/api/v1/ministries/{ministryId}/members/{memberId}", ministry.getId(), member.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))

                // ASSERT HTTP
                .andExpect(status().isNoContent());

        // ASSERT DATABASE
        MinistryEntity savedMinistry = jpaMinistryRepository.findByIdWithMembers(ministry.getId()).orElseThrow();
        MinistryMemberEntity updatedMember = savedMinistry.getMembers().stream()
                .filter(m -> m.getUserId().equals(member.getId()))
                .findFirst()
                .orElseThrow();
        assertEquals(MinistryRole.MINISTRY_LEADER, updatedMember.getRole());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when role is null")
    void shouldReturnBadRequestWhenRoleIsNull() throws Exception {
        // ARRANGE
        User admin = createAndSaveUser("Admin", "admin@test.com", UserRole.ADMIN);
        User member = createAndSaveUser("Member", "member@test.com", UserRole.MEMBER);
        MinistryEntity ministry = createAndSaveMinistryEntity("Praise", "Description", admin.getId(), "photo.jpg");

        addMemberToMinistry(ministry, member.getId(), MinistryRole.MINISTRY_MEMBER);

        // ACT & ASSERT
        mockMvc.perform(patch("/api/v1/ministries/{ministryId}/members/{memberId}", ministry.getId(), member.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\": null}")
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    // ========== AUTHENTICATION TESTS ==========

    @Test
    @DisplayName("Should return 401 Unauthorized when no token is provided for create")
    void shouldReturnUnauthorizedWhenNoTokenForCreate() throws Exception {
        // ARRANGE
        CreateMinistryRequest request = new CreateMinistryRequest(
                "Ministry", "Description content", UUID.randomUUID()
        );

        MockMultipartFile file = new MockMultipartFile("file", "file.jpg", "image/jpeg", "content".getBytes());
        MockMultipartFile requestPart = new MockMultipartFile("request", "", "application/json",
                jsonMapper.writeValueAsBytes(request));

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/ministries")
                        .file(file)
                        .file(requestPart))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when no token is provided for delete")
    void shouldReturnUnauthorizedWhenNoTokenForDelete() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(delete("/api/v1/ministries/{ministryId}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when no token is provided for my-ministries")
    void shouldReturnUnauthorizedWhenNoTokenForMyMinistries() throws Exception {
        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/ministries/my-ministries"))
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

    private MinistryEntity createAndSaveMinistryEntity(String name, String description, UUID leaderId, String imageKey) {
        MinistryEntity entity = new MinistryEntity();
        entity.setId(UUID.randomUUID());
        entity.setName(name);
        entity.setDescription(description);
        entity.setLeaderId(leaderId);
        entity.setImageKey(imageKey);
        entity.setCreatedAt(LocalDateTime.now());
        return jpaMinistryRepository.save(entity);
    }

    private void addMemberToMinistry(MinistryEntity ministry, UUID userId, MinistryRole role) {
        MinistryMemberId memberId = new MinistryMemberId(ministry.getId(), userId);
        MinistryMemberEntity memberEntity = new MinistryMemberEntity();
        memberEntity.setId(memberId);
        memberEntity.setMinistry(ministry);
        memberEntity.setRole(role);
        memberEntity.setJoinedAt(LocalDateTime.now());

        ministry.getMembers().add(memberEntity);
        jpaMinistryRepository.save(ministry);
    }
}