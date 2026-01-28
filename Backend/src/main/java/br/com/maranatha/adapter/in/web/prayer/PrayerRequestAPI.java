package br.com.maranatha.adapter.in.web.prayer;

import br.com.maranatha.adapter.in.web.prayer.dto.CreatePrayerRequestWebDTO;
import br.com.maranatha.adapter.in.web.prayer.dto.PrayerFeedResponse;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "Prayer Requests", description = "Endpoints for managing prayer requests")
@SuppressWarnings("unused")
public interface PrayerRequestAPI {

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
    ResponseEntity<Void> create(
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
    @ApiResponse(responseCode = "200", description = "Feed retrieved successfully")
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
    @ApiResponse(responseCode = "200", description = "List retrieved successfully")
    ResponseEntity<Page<PrayerFeedResponse>> listMine(
            @Parameter(hidden = true) Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );
}