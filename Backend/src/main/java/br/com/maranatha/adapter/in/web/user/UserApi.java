package br.com.maranatha.adapter.in.web.user;

import br.com.maranatha.adapter.in.web.exception.ApiErrorResponse;
import br.com.maranatha.adapter.in.web.user.dto.CreateUserRequest;
import br.com.maranatha.adapter.in.web.user.dto.CreateUserResponse;
import br.com.maranatha.adapter.in.web.user.dto.UpdateUserRequest;
import br.com.maranatha.adapter.in.web.user.dto.UploadPhotoResponse;
import br.com.maranatha.adapter.in.web.user.dto.UserDetailResponse;
import br.com.maranatha.adapter.in.web.user.dto.UserSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@Tag(name = "User Management", description = "Endpoints for user registration, profile retrieval, profile update, photo upload, listing, and user details.")
@SuppressWarnings("unused")
public interface UserApi {

    @Operation(summary = "Register a new user", description = "Creates a new user account in the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data (e.g., invalid email, weak password)",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email already registered",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<CreateUserResponse> create(
            @RequestBody(description = "User registration data") CreateUserRequest request,
            @Parameter(hidden = true) UriComponentsBuilder uriBuilder
    );

    @Operation(summary = "Get current user profile", description = "Retrieves the summary information of the authenticated user.")
    @SecurityRequirement(name = "bearer-jwt")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "User not authenticated",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<UserSummaryResponse> getMe(@Parameter(hidden = true) Jwt jwt);

    @Operation(summary = "Upload profile photo",
            description = "Uploads a profile picture for the user. Allowed formats: JPEG, PNG and JPG. Maximum size is 5 MB.")
    @SecurityRequirement(name = "bearer-jwt")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Photo uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file (empty or unsupported format)",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "403", description = "Access denied (User trying to update another user's photo)",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "413", description = "File size exceeds the limit",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<UploadPhotoResponse> uploadPhoto(
            @Parameter(description = "UUID of the user") UUID userId,
            @Parameter(description = "Image file (JPEG/PNG)", content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE)) MultipartFile file
    );

    @Operation(
            summary = "Search users (Admin only)",
            description = "Search for users by name or email using a partial match (case-insensitive). " +
                    "Returns a paginated list of user summaries. " +
                    "**Restricted to Administrators.**"
    )
    @SecurityRequirement(name = "bearer-jwt")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Page retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (User is not an Admin)", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    ResponseEntity<Page<UserSummaryResponse>> searchUsers(
            @Parameter(description = "Search term (Name or Email)", example = "Matheus")
            @RequestParam(required = false) String query,

            @Parameter(description = "Page number (0..N)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(
            summary = "List all users (Admin only)",
            description = "Returns a paginated list with all registered users. **Restricted to Administrators.**"
    )
    @SecurityRequirement(name = "bearer-jwt")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Page retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (User is not an Admin)", content = @Content)
    })
    ResponseEntity<Page<UserSummaryResponse>> getAllUsers(
            @Parameter(description = "Page number (0..N)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(
            summary = "Get user summary by ID",
            description = "Returns the public summary information of a user by ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found successfully"),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<UserSummaryResponse> getUserById(
            @Parameter(description = "UUID of the user") UUID userId
    );

    @Operation(
            summary = "Get user details by ID",
            description = "Returns detailed user information. Access is allowed for the authenticated user requesting their own data or for administrators."
    )
    @SecurityRequirement(name = "bearer-jwt")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Missing or invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (User is neither the target user nor an admin)", content = @Content),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<UserDetailResponse> getUserDetails(
            @Parameter(description = "UUID of the user") UUID userId,
            @Parameter(hidden = true) Jwt jwt
    );

    @Operation(
            summary = "Update current user profile",
            description = "Updates the authenticated user's profile information. Only the authenticated user can update their own account through this endpoint."
    )
    @SecurityRequirement(name = "bearer-jwt")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Missing or invalid token)", content = @Content),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email or CPF already registered",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<UserDetailResponse> updateUser(
            @Parameter(hidden = true) Jwt jwt,
            @RequestBody(description = "User profile update data") UpdateUserRequest request
    );
}
