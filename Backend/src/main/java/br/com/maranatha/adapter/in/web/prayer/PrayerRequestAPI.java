package br.com.maranatha.adapter.in.web.prayer;

import br.com.maranatha.adapter.in.web.prayer.dto.CreatePrayerRequestWebDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Prayer Requests", description = "Endpoints for managing prayer requests")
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
}