package br.com.maranatha.adapter.in.web.prayer;

import br.com.maranatha.adapter.in.web.prayer.dto.CreatePrayerRequestWebDTO;
import br.com.maranatha.adapter.in.web.prayer.dto.PrayerFeedResponse;
import br.com.maranatha.adapter.in.web.prayer.dto.UpdatePrayerRequestStatusWebDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@Tag(name = "Prayer Requests", description = "Endpoints for managing prayer requests")
@SuppressWarnings("unused")
public interface PrayerRequestApi {

    @Operation(
            summary = "Create a new prayer request",
            description = "Creates a new prayer request. This endpoint is public. " +
                    "If the user is authenticated, their ID is automatically linked. " +
                    "If unauthenticated (Guest), the 'guestName' field is used unless 'isAnonymous' is set to true."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Prayer request created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data (e.g., text too short or missing fields)", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    ResponseEntity<PrayerFeedResponse> create(
            @Parameter(description = "Prayer request payload", required = true)
            @RequestBody @Valid CreatePrayerRequestWebDTO requestDTO,

            @Parameter(hidden = true) // Hides authentication object from Swagger UI
            Authentication authentication
    );

    @Operation(
            summary = "List public prayer feed",
            description = "Returns a paginated list of public prayer requests. " +
                    "Private requests are excluded. " +
                    "Anonymous requests hide the author's name."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Feed retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid or missing token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Access denied (Insufficient permissions)", content = @Content),
    })
    ResponseEntity<Page<PrayerFeedResponse>> listPublic(
            @Parameter(description = "Page number (0..N)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(
            summary = "Admin: List ALL prayer requests",
            description = "Returns a paginated list of ALL prayer requests, including private ones. " +
                    "Requires ADMIN role. " +
                    "Privacy is respected: Anonymous requests remain anonymous, even for administrators."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Full list retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid or missing token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Access denied (Requires ADMIN role)", content = @Content)
    })
    ResponseEntity<Page<PrayerFeedResponse>> listAll(
            @Parameter(description = "Page number (0..N)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(
            summary = "List MY prayer requests",
            description = "Returns a paginated list of prayer requests created by the logged-in user. " +
                    "Includes PRIVATE and ANONYMOUS requests."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (User must be logged in)", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    ResponseEntity<Page<PrayerFeedResponse>> listMine(
            @Parameter(hidden = true) Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Delete a prayer request", description = "Deletes a request. Only the author or an ADMIN can delete it.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized (User must be logged in)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (You are not the author nor an Admin)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Prayer request not found", content = @Content)
    })
    ResponseEntity<Void> delete(
            @Parameter(description = "ID of the request") @PathVariable UUID id,
            @Parameter(hidden = true) Authentication authentication
    );

    @Operation(
            summary = "Admin: Update prayer request status",
            description = "Updates the status of a prayer request (e.g. from RECEIVED to PRAYED). " +
                    "Restricted to Administrators."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input (e.g. missing status)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Requires ADMIN role)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Prayer request not found", content = @Content)
    })
    ResponseEntity<PrayerFeedResponse> updateStatus(
            @Parameter(description = "ID of the request") @PathVariable UUID id,
            @Parameter(description = "Status update payload") @RequestBody @Valid UpdatePrayerRequestStatusWebDTO requestDTO,
            @Parameter(hidden = true) Authentication authentication
    );
}