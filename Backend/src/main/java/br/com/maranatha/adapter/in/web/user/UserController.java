package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.user.dto.CreateUserRequest;
import br.com.maranatha.adapter.in.web.user.dto.CreateUserResponse;
import br.com.maranatha.adapter.in.web.user.dto.UploadPhotoResponse;
import br.com.maranatha.adapter.in.web.user.dto.UserSummaryResponse;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.port.in.user.*;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController implements UserApi{

    private final CreateUserUseCase createUserUseCase;
    private final GetUserSummaryUseCase getUserSummaryUseCase;
    private final UploadUserPhotoUseCase uploadUserPhotoUseCase;
    private final SearchUsersUseCase searchUsersUseCase;
    private final StorageProperties storageProperties;
    private final UserWebMapper userWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    // defining allowed types of images for user profile pictures
    private static final List<String> ALLOWED_TYPES = List.of("image/jpeg", "image/png", "image/jpg");
    // maximum file size allowed for user profile pictures (5MB)
    private static final long MAX_FILE_SIZE = 5L * 1024L * 1024L; // 5MB in bytes

    public UserController(CreateUserUseCase createUserUseCase, GetUserSummaryUseCase getUserSummaryUseCase, UploadUserPhotoUseCase uploadUserPhotoUseCase, SearchUsersUseCase searchUsersUseCase, StorageProperties storageProperties, UserWebMapper userWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createUserUseCase = createUserUseCase;
        this.getUserSummaryUseCase = getUserSummaryUseCase;
        this.uploadUserPhotoUseCase = uploadUserPhotoUseCase;
        this.searchUsersUseCase = searchUsersUseCase;
        this.storageProperties = storageProperties;
        this.userWebMapper = userWebMapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @PostMapping
    @Override
    public ResponseEntity<CreateUserResponse> create(@RequestBody @Valid CreateUserRequest request,
                                                     UriComponentsBuilder uriBuilder) {

        CreateUserCommand command = userWebMapper.toCommand(request);
        User createdUser = createUserUseCase.execute(command);
        CreateUserResponse response = userWebMapper.toCreateResponse(createdUser);

        URI location = uriLocationBuilderHelper.buildLocationUri(createdUser.getId());

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/me")
    @Override
    public ResponseEntity<UserSummaryResponse> getMe(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        User user = getUserSummaryUseCase.execute(userId);
        UserSummaryResponse response = userWebMapper.toSummaryResponse(user);
        return ResponseEntity.ok(response);
    }

    @PatchMapping(value = "/{userId}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("#userId.toString() == authentication.name")
    @Override
    public ResponseEntity<UploadPhotoResponse> uploadPhoto(@PathVariable UUID userId,
                                                           @RequestParam("file") MultipartFile file
    ) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidImageException(String.format("File size exceeds maximum allowed size of %d MB",
                    MAX_FILE_SIZE / (1024 * 1024)));
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported media type");
        }

        String objectKey = uploadUserPhotoUseCase.execute(
                userId,
                file.getInputStream(),
                file.getContentType(),
                file.getOriginalFilename()
        );

        String baseUrl = storageProperties.getPublicUrl();
        if (baseUrl.endsWith("/")) { // Clean a possible solitary '/' at the end of the url
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        return ResponseEntity.ok(new UploadPhotoResponse(baseUrl + "/" + objectKey));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Page<UserSummaryResponse>> searchUsers(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size)
    {
        SearchUsersQuery searchQuery = new SearchUsersQuery(query, page, size);
        Page<User> users = searchUsersUseCase.execute(searchQuery);
        return ResponseEntity.ok(users.map(userWebMapper::toSummaryResponse));
    }
}