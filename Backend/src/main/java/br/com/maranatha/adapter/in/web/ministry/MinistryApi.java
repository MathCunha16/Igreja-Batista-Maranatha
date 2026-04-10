package br.com.maranatha.adapter.in.web.ministry;

import br.com.maranatha.adapter.in.web.ministry.dto.*;
import br.com.maranatha.application.port.in.ministry.MinistryMemberOutput;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Tag(name = "Ministry Management", description = "Endpoints for Ministry management.")
@SuppressWarnings("unused")
public interface MinistryApi {

    @Operation(
            summary = "Create a new ministry (Admin only)",
            description = "Creates a new ministry with an image. " +
                    "Requires MULTIPART_FORM_DATA. The 'request' part must be a JSON string. " +
                    "**Restricted to Administrators.**"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ministry created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input (e.g. invalid JSON, missing file, name already exists or invalid Leader ID)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (User is not an Admin)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Leader user not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Ministry name already exists", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    ResponseEntity<MinistryViewResponse> create(
            @Parameter(
                    description = "Ministry data (JSON)",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
            @RequestPart("request") @Valid CreateMinistryRequest request,

            @Parameter(
                    description = "Image file (JPEG/PNG)",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)
            )
            @RequestPart("file") MultipartFile file
    ) throws IOException;

    @Operation(
            summary = "Delete a ministry (Admin only)",
            description = "Deletes an existing ministry and removes its associated image from storage. " +
                    "**Restricted to Administrators.**"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ministry deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (User is not an Admin)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Ministry not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    ResponseEntity<Void> delete(
            @Parameter(description = "Ministry ID", required = true)
            @PathVariable UUID ministryId
    );

    @Operation(
            summary = "List all ministries (Paginated)",
            description = "Returns a paginated list of all registered ministries. You can control the page number and size."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Page retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    ResponseEntity<Page<MinistryViewResponse>> listAll(
            @Parameter(description = "Page number (0..N)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(
            summary = "Get ministry details",
            description = "Retrieves detailed information about a specific ministry by its ID. " +
                    "Useful for deep linking or displaying a full profile page."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ministry found successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid token)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Ministry not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/{ministryId}")
    ResponseEntity<MinistryViewResponse> getById(
            @Parameter(description = "Ministry ID", required = true)
            @PathVariable UUID ministryId
    );

    @Operation(
            summary = "List my ministries (Paginated)",
            description = "Returns a paginated list of ministries where the **authenticated user** is a member. " +
                    "The user ID is extracted safely from the authentication token."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Page retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Token missing or invalid)", content = @Content),
            @ApiResponse(responseCode = "404", description = "User not found in local database", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    ResponseEntity<Page<MinistryViewResponse>> listByUserId(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt,

            @Parameter(description = "Page number (0..N)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(
            summary = "List ministry members (Paginated)",
            description = "Returns a paginated list of members for a specific ministry. " +
                    "Includes details like full name, profile image, role (LEADER/MEMBER), and join date."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Page of members retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Ministry not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/{ministryId}/members")
    ResponseEntity<Page<MinistryMemberOutput>> listMembers(
            @Parameter(description = "Ministry ID", required = true)
            @PathVariable UUID ministryId,

            @Parameter(description = "Page number (0..N)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(
            summary = "Update a ministry (Admin only)",
            description = "Updates an existing ministry. This is a partial update (PATCH). " +
                    "You can update the name, description, leader, or image. " +
                    "All fields in the JSON 'request' are optional. The 'file' is also optional. " +
                    "**Restricted to Administrators.**"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ministry updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input (e.g. invalid file type)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (User is not an Admin)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Ministry or Leader not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "New ministry name already exists", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PatchMapping(value = "/{ministryId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<MinistryViewResponse> update(
            @Parameter(description = "Ministry ID", required = true)
            @PathVariable UUID ministryId,

            @Parameter(
                    description = "Update data (JSON). Send only fields you want to change.",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
            @RequestPart("request") @Valid UpdateMinistryRequest request,

            @Parameter(
                    description = "New Image file (Optional). If provided, replaces the current image.",
                    required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)
            )
            @RequestPart(value = "file", required = false) MultipartFile file
    ) throws IOException;

    @Operation(
            summary = "Add members to a ministry (Admin & Ministry Leader only)",
            description = "Adds a batch of users to a ministry with specific roles. " +
                    "**Restricted to Administrators or the Ministry Leader.**"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Members added successfully and ministry returned"),
            @ApiResponse(responseCode = "400", description = "Invalid input (e.g. empty list, null user, invalid role)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (User is not an Admin or the Ministry Leader)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Ministry or User(s) not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "One or more users are already members of this ministry", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PostMapping(value = "/{ministryId}/members", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<MinistryViewResponse> addMembers(
            @Parameter(description = "Ministry ID", required = true)
            @PathVariable UUID ministryId,

            @Parameter(description = "List of members to add", required = true)
            @RequestBody @Valid AddMembersRequest request
    );


    @Operation(
            summary = "Remove members from a ministry (Admin & Ministry Leader only)",
            description = "Removes a batch of users from a ministry based on their IDs. " +
                    "**Restricted to Administrators or the Ministry Leader.**"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Members removed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input (e.g. empty list)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (User is not an Admin or the Ministry Leader)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Ministry not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @DeleteMapping(value = "/{ministryId}/members", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> removeMembers(
            @Parameter(description = "Ministry ID", required = true)
            @PathVariable UUID ministryId,

            @Parameter(description = "List of member IDs to remove", required = true)
            @RequestBody @Valid RemoveMembersRequest request
    );

    @Operation(
            summary = "Update member role",
            description = "Updates the role of a specific member within a ministry (e.g., promote to LEADER or demote to MEMBER). " +
                    "This operation validates business rules, such as preventing the removal of the last leader."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Role updated successfully"),
            @ApiResponse(responseCode = "400", description = "Business rule violation (e.g., Ministry must have at least one Leader)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Ministry or Member not found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PatchMapping("/{ministryId}/members/{memberId}")
    ResponseEntity<Void> updateMemberRole(
            @Parameter(description = "Ministry ID", required = true)
            @PathVariable UUID ministryId,

            @Parameter(description = "Member (User) ID", required = true)
            @PathVariable UUID memberId,

            @Parameter(description = "New role data", required = true)
            @RequestBody @Valid UpdateMemberRoleRequest request
    );
}