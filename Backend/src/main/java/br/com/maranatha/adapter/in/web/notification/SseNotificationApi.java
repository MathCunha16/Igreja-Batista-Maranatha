package br.com.maranatha.adapter.in.web.notification;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Tag(name = "Notifications", description = "Endpoints for managing real-time system notifications (SSE)")
public interface SseNotificationApi {

    @Operation(
            summary = "Subscribe to photo import notifications",
            description = "Establishes a persistent Server-Sent Events (SSE) connection to receive real-time updates about the Google Photos import process."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "SSE connection established successfully, returning event stream"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized (missing or invalid token)"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied (ADMIN scope required)"
            )
    })
    @GetMapping(value = "/photo-importer/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    ResponseEntity<SseEmitter> importNotifications(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt
    );
}
