package br.com.maranatha.adapter.in.web.album;

import br.com.maranatha.adapter.in.web.album.dto.CreateAlbumRequest;
import br.com.maranatha.adapter.in.web.album.dto.CreatePhotoRequest;
import br.com.maranatha.adapter.out.persistence.album.AlbumEntity;
import br.com.maranatha.adapter.out.persistence.album.SpringDataAlbumRepository;
import br.com.maranatha.adapter.out.persistence.album.photo.PhotoEntity;
import br.com.maranatha.adapter.out.persistence.album.photo.SpringDataPhotoRepository;
import br.com.maranatha.adapter.out.persistence.culto.CultoEntity;
import br.com.maranatha.adapter.out.persistence.culto.SpringDataCultoRepository;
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
import br.com.maranatha.adapter.in.web.album.dto.ImportGooglePhotosRequest;
import br.com.maranatha.adapter.in.web.album.dto.N8nImportCallbackRequest;
import br.com.maranatha.application.port.out.external.photo.ImportPhotosNotifierPort;
import br.com.maranatha.application.port.out.notification.NotificationPort;
import br.com.maranatha.application.port.out.notification.dto.NotificationEvent;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Integration Tests for AlbumController")
class AlbumControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private ImportPhotosNotifierPort importPhotosNotifierPort;

    @MockitoBean
    private NotificationPort notificationPort;

    @Autowired
    private SpringDataAlbumRepository albumRepository;

    @Autowired
    private SpringDataCultoRepository cultoRepository;

    @Autowired
    private SpringDataEventRepository eventRepository;

    @Autowired
    private SpringDataPhotoRepository photoRepository;

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    @Test
    @DisplayName("Should create an album successfully (Admin Only)")
    void shouldCreateAlbumSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin User", "album-admin@test.com", UserRole.ADMIN);
        EventEntity event = createAndSaveEventEntity("Youth Conference", "youth-conference");
        CreateAlbumRequest request = new CreateAlbumRequest(
                "Conference Album",
                "Best moments from the event",
                null,
                event.getId(),
                "https://example.com/album"
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cover.jpg",
                "image/jpeg",
                "cover-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        mockMvc.perform(multipart("/api/v1/albums")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/albums/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value(request.title()))
                .andExpect(jsonPath("$.eventId").value(event.getId().toString()))
                .andExpect(jsonPath("$.externalLinkUrl").value(request.externalLinkUrl()));

        assertFalse(albumRepository.findAll().isEmpty());
    }

    @Test
    @DisplayName("Should return 401 Unauthorized when creating without token")
    void shouldReturn401WhenCreatingWithoutToken() throws Exception {
        mockMvc.perform(multipart("/api/v1/albums"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 400 Bad Request when creating with invalid data")
    void shouldReturn400WhenCreatingWithInvalidData() throws Exception {
        User admin = createAndSaveUser("Admin", "album-admin-invalid@test.com", UserRole.ADMIN);
        CreateAlbumRequest invalidRequest = new CreateAlbumRequest(
                "",
                "Description",
                null,
                null,
                null
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cover.jpg",
                "image/jpeg",
                "cover-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(invalidRequest)
        );

        mockMvc.perform(multipart("/api/v1/albums")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to create album")
    void shouldReturnForbiddenForNonAdminCreate() throws Exception {
        User member = createAndSaveUser("Member", "album-member@test.com", UserRole.MEMBER);
        CreateAlbumRequest request = new CreateAlbumRequest(
                "Album",
                "Description",
                null,
                null,
                null
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cover.jpg",
                "image/jpeg",
                "cover-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        mockMvc.perform(multipart("/api/v1/albums")
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should get album by ID successfully")
    void shouldGetAlbumByIdSuccessfully() throws Exception {
        CultoEntity culto = createAndSaveCultoEntity("Sunday Service");
        AlbumEntity album = createAndSaveAlbumEntity("Sunday Album", culto, null);

        mockMvc.perform(get("/api/v1/albums/{id}", album.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(album.getId().toString()))
                .andExpect(jsonPath("$.title").value(album.getTitle()))
                .andExpect(jsonPath("$.cultoId").value(culto.getId().toString()));
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent album by ID")
    void shouldReturnNotFoundOnGetById() throws Exception {
        mockMvc.perform(get("/api/v1/albums/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should list all albums with pagination")
    void shouldListAllAlbumsWithPagination() throws Exception {
        createAndSaveAlbumEntity("Album 1", null, null);
        createAndSaveAlbumEntity("Album 2", null, null);

        mockMvc.perform(get("/api/v1/albums")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("Should update an album successfully without changing cover photo (Admin Only)")
    void shouldUpdateAlbumSuccessfullyWithoutFile() throws Exception {
        User admin = createAndSaveUser("Admin", "album-update-admin@test.com", UserRole.ADMIN);
        AlbumEntity album = createAndSaveAlbumEntity("Old Album", null, null);
        CreateAlbumRequest request = new CreateAlbumRequest(
                "Updated Album",
                "Updated description",
                null,
                null,
                "https://example.com/new-link"
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/albums/{id}", album.getId())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(request.title()))
                .andExpect(jsonPath("$.description").value(request.description()))
                .andExpect(jsonPath("$.externalLinkUrl").value(request.externalLinkUrl()));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to update album")
    void shouldReturnForbiddenForNonAdminUpdate() throws Exception {
        User member = createAndSaveUser("Member", "album-update-member@test.com", UserRole.MEMBER);
        AlbumEntity album = createAndSaveAlbumEntity("Album", null, null);
        CreateAlbumRequest request = new CreateAlbumRequest(
                "Updated Album",
                "Updated description",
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

        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/v1/albums/{id}", album.getId())
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should delete an album successfully (Admin Only)")
    void shouldDeleteAlbumSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "album-delete-admin@test.com", UserRole.ADMIN);
        AlbumEntity album = createAndSaveAlbumEntity("Delete Album", null, null);

        mockMvc.perform(delete("/api/v1/albums/{id}", album.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNoContent());

        assertFalse(albumRepository.existsById(album.getId()));
    }

    @Test
    @DisplayName("Should delete an album with photos successfully (Admin Only)")
    void shouldDeleteAlbumWithPhotosSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "album-delete-photos-admin@test.com", UserRole.ADMIN);
        AlbumEntity album = createAndSaveAlbumEntity("Delete Album With Photos", null, null);
        createAndSavePhotoEntity(album, "Photo 1");
        createAndSavePhotoEntity(album, "Photo 2");

        mockMvc.perform(delete("/api/v1/albums/{id}", album.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNoContent());

        assertFalse(albumRepository.existsById(album.getId()));
    }

    @Test
    @DisplayName("Should add photo to album successfully (Admin Only)")
    void shouldAddPhotoSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "album-photo-admin@test.com", UserRole.ADMIN);
        AlbumEntity album = createAndSaveAlbumEntity("Album with Photos", null, null);
        CreatePhotoRequest request = new CreatePhotoRequest("Photo caption");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "photo.jpg",
                "image/jpeg",
                "photo-content".getBytes()
        );

        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                "application/json",
                jsonMapper.writeValueAsBytes(request)
        );

        mockMvc.perform(multipart("/api/v1/albums/{albumId}/photos", album.getId())
                        .file(file)
                        .file(requestPart)
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/albums/[0-9a-fA-F-]{36}/photos/[0-9a-fA-F-]{36}$")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.albumId").value(album.getId().toString()))
                .andExpect(jsonPath("$.caption").value(request.caption()));

        assertFalse(photoRepository.findAll().isEmpty());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to add photo")
    void shouldReturnForbiddenForNonAdminAddPhoto() throws Exception {
        User member = createAndSaveUser("Member", "album-photo-member@test.com", UserRole.MEMBER);
        AlbumEntity album = createAndSaveAlbumEntity("Album with Photos", null, null);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "photo.jpg",
                "image/jpeg",
                "photo-content".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/albums/{albumId}/photos", album.getId())
                        .file(file)
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should get photo by ID successfully")
    void shouldGetPhotoByIdSuccessfully() throws Exception {
        AlbumEntity album = createAndSaveAlbumEntity("Album", null, null);
        PhotoEntity photo = createAndSavePhotoEntity(album, "Caption");

        mockMvc.perform(get("/api/v1/albums/photos/{photoId}", photo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(photo.getId().toString()))
                .andExpect(jsonPath("$.albumId").value(album.getId().toString()))
                .andExpect(jsonPath("$.caption").value(photo.getCaption()));
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent photo by ID")
    void shouldReturnNotFoundWhenGettingPhotoById() throws Exception {
        mockMvc.perform(get("/api/v1/albums/photos/{photoId}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should list all photos by album with pagination")
    void shouldListAllPhotosByAlbumWithPagination() throws Exception {
        AlbumEntity album = createAndSaveAlbumEntity("Album", null, null);
        createAndSavePhotoEntity(album, "Caption 1");
        createAndSavePhotoEntity(album, "Caption 2");

        mockMvc.perform(get("/api/v1/albums/{albumId}/photos", album.getId())
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    @DisplayName("Should update photo caption successfully (Admin Only)")
    void shouldUpdatePhotoCaptionSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "album-photo-update-admin@test.com", UserRole.ADMIN);
        AlbumEntity album = createAndSaveAlbumEntity("Album", null, null);
        PhotoEntity photo = createAndSavePhotoEntity(album, "Old caption");
        CreatePhotoRequest request = new CreatePhotoRequest("Updated caption");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/albums/photos/{photoId}", photo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(photo.getId().toString()))
                .andExpect(jsonPath("$.caption").value(request.caption()));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to update photo caption")
    void shouldReturnForbiddenForNonAdminUpdatePhotoCaption() throws Exception {
        User member = createAndSaveUser("Member", "album-photo-update-member@test.com", UserRole.MEMBER);
        AlbumEntity album = createAndSaveAlbumEntity("Album", null, null);
        PhotoEntity photo = createAndSavePhotoEntity(album, "Old caption");
        CreatePhotoRequest request = new CreatePhotoRequest("Updated caption");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/albums/photos/{photoId}", photo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should delete photo successfully (Admin Only)")
    void shouldDeletePhotoSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "album-photo-delete-admin@test.com", UserRole.ADMIN);
        AlbumEntity album = createAndSaveAlbumEntity("Album", null, null);
        PhotoEntity photo = createAndSavePhotoEntity(album, "Caption");

        mockMvc.perform(delete("/api/v1/albums/photos/{photoId}", photo.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNoContent());

        assertFalse(photoRepository.existsById(photo.getId()));
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to delete photo")
    void shouldReturnForbiddenForNonAdminDeletePhoto() throws Exception {
        User member = createAndSaveUser("Member", "album-photo-delete-member@test.com", UserRole.MEMBER);
        AlbumEntity album = createAndSaveAlbumEntity("Album", null, null);
        PhotoEntity photo = createAndSavePhotoEntity(album, "Caption");

        mockMvc.perform(delete("/api/v1/albums/photos/{photoId}", photo.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to delete album")
    void shouldReturnForbiddenForNonAdminDelete() throws Exception {
        User member = createAndSaveUser("Member", "album-delete-member@test.com", UserRole.MEMBER);
        AlbumEntity album = createAndSaveAlbumEntity("Delete Album", null, null);

        mockMvc.perform(delete("/api/v1/albums/{id}", album.getId())
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should import Google Photos successfully (Admin Only)")
    void shouldImportGooglePhotosSuccessfully() throws Exception {
        User admin = createAndSaveUser("Admin", "album-import-admin@test.com", UserRole.ADMIN);
        AlbumEntity album = createAndSaveAlbumEntity("Import Album", null, null);
        ImportGooglePhotosRequest request = new ImportGooglePhotosRequest("https://photos.google.com/share/some-album");

        mockMvc.perform(post("/api/v1/albums/{albumId}/import-google-photos", album.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isAccepted());

        verify(importPhotosNotifierPort).notifyImport(
                album.getId(),
                "https://photos.google.com/share/some-album",
                admin.getId()
        );
    }

    @Test
    @DisplayName("Should return 400 Bad Request when importing with invalid Google Photos URL")
    void shouldReturn400WhenImportingWithInvalidUrl() throws Exception {
        User admin = createAndSaveUser("Admin", "album-import-invalid-url@test.com", UserRole.ADMIN);
        AlbumEntity album = createAndSaveAlbumEntity("Import Album", null, null);
        ImportGooglePhotosRequest request = new ImportGooglePhotosRequest("invalid-url");

        mockMvc.perform(post("/api/v1/albums/{albumId}/import-google-photos", album.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 404 Not Found when importing Google Photos for non-existent album")
    void shouldReturn404WhenImportingForNonExistentAlbum() throws Exception {
        User admin = createAndSaveUser("Admin", "album-import-non-existent@test.com", UserRole.ADMIN);
        UUID nonExistentId = UUID.randomUUID();
        ImportGooglePhotosRequest request = new ImportGooglePhotosRequest("https://photos.google.com/share/some-album");

        mockMvc.perform(post("/api/v1/albums/{albumId}/import-google-photos", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin tries to import Google Photos")
    void shouldReturn403WhenNonAdminImportsGooglePhotos() throws Exception {
        User member = createAndSaveUser("Member", "album-import-member@test.com", UserRole.MEMBER);
        AlbumEntity album = createAndSaveAlbumEntity("Import Album", null, null);
        ImportGooglePhotosRequest request = new ImportGooglePhotosRequest("https://photos.google.com/share/some-album");

        mockMvc.perform(post("/api/v1/albums/{albumId}/import-google-photos", album.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should process import callback successfully with SUCCESS status")
    void shouldProcessImportCallbackWithSuccess() throws Exception {
        User admin = createAndSaveUser("Admin", "album-callback-admin@test.com", UserRole.ADMIN);
        UUID albumId = UUID.randomUUID();
        N8nImportCallbackRequest request = new N8nImportCallbackRequest(albumId, admin.getId(), "SUCCESS", null);

        mockMvc.perform(post("/api/v1/albums/import-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk());

        verify(notificationPort).sendNotification(
                admin.getId(),
                new NotificationEvent("IMPORT_STATUS", "SUCCESS", albumId, "The Album was Imported Successfully!")
        );
    }

    @Test
    @DisplayName("Should process import callback successfully with FAILED status")
    void shouldProcessImportCallbackWithFailure() throws Exception {
        User admin = createAndSaveUser("Admin", "album-callback-admin-fail@test.com", UserRole.ADMIN);
        UUID albumId = UUID.randomUUID();
        N8nImportCallbackRequest request = new N8nImportCallbackRequest(albumId, admin.getId(), "FAILED", "Error scraping photos");

        mockMvc.perform(post("/api/v1/albums/import-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(admin.getId().toString())
                                .claim("scope", "ADMIN"))))
                .andExpect(status().isOk());

        verify(notificationPort).sendNotification(
                admin.getId(),
                new NotificationEvent("IMPORT_STATUS", "FAILED", albumId, "Error scraping photos")
        );
    }

    @Test
    @DisplayName("Should return 403 Forbidden when non-admin calls import callback")
    void shouldReturn403WhenNonAdminCallsCallback() throws Exception {
        User member = createAndSaveUser("Member", "album-callback-member@test.com", UserRole.MEMBER);
        UUID albumId = UUID.randomUUID();
        N8nImportCallbackRequest request = new N8nImportCallbackRequest(albumId, member.getId(), "SUCCESS", null);

        mockMvc.perform(post("/api/v1/albums/import-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request))
                        .with(jwt().jwt(builder -> builder
                                .subject(member.getId().toString())
                                .claim("scope", "MEMBER"))))
                .andExpect(status().isForbidden());
    }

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

    private AlbumEntity createAndSaveAlbumEntity(String title, CultoEntity culto, EventEntity event) {
        AlbumEntity entity = new AlbumEntity();
        entity.setId(UUID.randomUUID());
        entity.setTitle(title);
        entity.setDescription("Album description");
        entity.setCoverPhotoUrl("http://storage.com/cover.jpg");
        entity.setCulto(culto);
        entity.setEvent(event);
        entity.setExternalLinkUrl("https://example.com/album");
        entity.setCreatedAt(LocalDateTime.now());
        return albumRepository.save(entity);
    }

    private CultoEntity createAndSaveCultoEntity(String title) {
        CultoEntity entity = new CultoEntity();
        entity.setId(UUID.randomUUID());
        entity.setTitle(title);
        entity.setDate(LocalDateTime.now().plusDays(1));
        entity.setDescription("Culto description");
        entity.setPreacherName("Pr. Teste");
        entity.setThumbnailUrl("http://storage.com/culto-thumbnail.jpg");
        entity.setCreatedAt(LocalDateTime.now());
        return cultoRepository.save(entity);
    }

    private EventEntity createAndSaveEventEntity(String title, String slug) {
        EventEntity entity = new EventEntity();
        entity.setId(UUID.randomUUID());
        entity.setTitle(title);
        entity.setSlug(slug);
        entity.setDescription("Event description long enough");
        entity.setLocation("Main Hall");
        entity.setStartDate(LocalDateTime.now().plusDays(5));
        entity.setBannerUrl("http://storage.com/banner.jpg");
        entity.setActive(true);
        entity.setCreatedAt(LocalDateTime.now());
        return eventRepository.save(entity);
    }

    private PhotoEntity createAndSavePhotoEntity(AlbumEntity album, String caption) {
        PhotoEntity entity = new PhotoEntity();
        entity.setId(UUID.randomUUID());
        entity.setAlbum(album);
        entity.setUrl("http://storage.com/photo.jpg");
        entity.setCaption(caption);
        entity.setCreatedAt(LocalDateTime.now());
        return photoRepository.save(entity);
    }
}