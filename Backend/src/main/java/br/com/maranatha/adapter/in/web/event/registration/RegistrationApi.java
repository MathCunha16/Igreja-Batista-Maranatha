package br.com.maranatha.adapter.in.web.event.registration;

import br.com.maranatha.adapter.in.web.event.registration.dto.CreateRegistrationRequest;
import br.com.maranatha.adapter.in.web.event.registration.dto.RegistrationViewResponse;
import br.com.maranatha.adapter.in.web.exception.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Registrations", description = "Endpoints for managing event registrations")
public interface RegistrationApi {

    @Operation(summary = "Register for an event", description = "Creates a new registration for the authenticated user in a specific event.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Registration created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = RegistrationViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event or user not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "User already registered or ticket sold out",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/events/{eventId}/registrations")
    ResponseEntity<RegistrationViewResponse> create(
            @PathVariable UUID eventId,
            @RequestBody @Valid CreateRegistrationRequest request,
            @AuthenticationPrincipal Jwt jwt
    );

    @Operation(summary = "List event registrations", description = "Retrieves a paginated list of all registrations for a specific event. Requires ADMIN role.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of registrations found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @GetMapping("/events/{eventId}/registrations")
    ResponseEntity<Page<RegistrationViewResponse>> getAllByEvent(
            @PathVariable UUID eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Get registration by ID", description = "Retrieves detailed information about a specific registration using its unique UUID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Registration found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Registration not found")
    })
    @GetMapping("/registrations/{id}")
    ResponseEntity<RegistrationViewResponse> getRegistrationById(@PathVariable UUID id);

    @Operation(summary = "Get my registrations", description = "Retrieves a paginated list of all registrations for the authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of user registrations found")
    })
    @GetMapping("/registrations/me")
    ResponseEntity<Page<RegistrationViewResponse>> getAllByUser(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Get registration QR Code", description = "Generates a signed QR Code image for the registration. Only the owner can access this resource.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "QR Code generated successfully",
                    content = @Content(mediaType = "image/png")),
            @ApiResponse(responseCode = "400", description = "Registration not paid",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied - not the owner",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Registration not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping(value = "/registrations/{registrationId}/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    ResponseEntity<Resource> getRegistrationQrCode(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID registrationId
    );
}
