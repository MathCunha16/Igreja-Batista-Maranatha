package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.user.dto.*;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.user.*;
import br.com.maranatha.domain.model.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Arrays;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController implements UserApi{

    private final CreateUserUseCase createUserUseCase;
    private final GetUserByIdUseCase getUserByIdUseCase;
    private final UploadUserPhotoUseCase uploadUserPhotoUseCase;
    private final SearchUsersUseCase searchUsersUseCase;
    private final GetAllUsersUseCase getAllUsersUseCase;
    private final GetUserDetailsUseCase getUserDetailsUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final UserWebMapper userWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public UserController(CreateUserUseCase createUserUseCase, GetUserByIdUseCase getUserByIdUseCase, UploadUserPhotoUseCase uploadUserPhotoUseCase, SearchUsersUseCase searchUsersUseCase, GetAllUsersUseCase getAllUsersUseCase, GetUserDetailsUseCase getUserDetailsUseCase, UpdateUserUseCase updateUserUseCase, UserWebMapper userWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createUserUseCase = createUserUseCase;
        this.getUserByIdUseCase = getUserByIdUseCase;
        this.uploadUserPhotoUseCase = uploadUserPhotoUseCase;
        this.searchUsersUseCase = searchUsersUseCase;
        this.getAllUsersUseCase = getAllUsersUseCase;
        this.getUserDetailsUseCase = getUserDetailsUseCase;
        this.updateUserUseCase = updateUserUseCase;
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
        User user = getUserByIdUseCase.execute(userId);
        UserSummaryResponse response = userWebMapper.toSummaryResponse(user);
        return ResponseEntity.ok(response);
    }

    @PatchMapping(value = "/{userId}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("#userId.toString() == authentication.name")
    @Override
    public ResponseEntity<UploadPhotoResponse> uploadPhoto(@PathVariable UUID userId,
                                                           @RequestParam("file") MultipartFile file
    ) {
        UploadUserPhotoCommand command = new UploadUserPhotoCommand(userId, file);
        UploadUserPhotoResult result = uploadUserPhotoUseCase.execute(command);
        return ResponseEntity.ok(userWebMapper.toUploadPhotoResponse(result));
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

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Page<UserSummaryResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size)
    {
        Page<User> users = getAllUsersUseCase.execute(page, size);
        return ResponseEntity.ok(users.map(userWebMapper::toSummaryResponse));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserSummaryResponse> getUserById(@PathVariable UUID userId) {
        User user = getUserByIdUseCase.execute(userId);
        return ResponseEntity.ok(userWebMapper.toSummaryResponse(user));
    }

    @GetMapping("details/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDetailResponse> getUserDetails(
            @PathVariable UUID userId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID requesterId = UUID.fromString(jwt.getClaimAsString("sub"));
        boolean isAdmin = isAdmin(jwt);
        User user = getUserDetailsUseCase.execute(requesterId, userId, isAdmin);
        return ResponseEntity.ok(userWebMapper.toDetailResponse(user));
    }

    @PatchMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDetailResponse> updateUser(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid UpdateUserRequest request
    ){
        UUID requesterId = UUID.fromString(jwt.getClaimAsString("sub"));
        UpdateUserCommand command = userWebMapper.toUpdateCommand(request, requesterId);
        User updatedUser = updateUserUseCase.execute(command);
        return ResponseEntity.ok(userWebMapper.toDetailResponse(updatedUser));
    }

    private boolean isAdmin(Jwt jwt) {
        String scope = jwt.getClaimAsString("scope");
        if (scope == null || scope.isBlank()) {
            return false;
        }

        return Arrays.asList(scope.split("\\s+")).contains("ADMIN");
    }
}