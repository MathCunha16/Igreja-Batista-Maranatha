package br.com.maranatha.adapter.in.web.event.registration;

import br.com.maranatha.adapter.in.web.event.registration.dto.*;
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

    @Operation(summary = "Register for an event", description = "Creates a new registration for the authenticated user in a specific event. If the event is paid, a billing will be automatically generated.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Registration created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = RegistrationViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error or business rule violation (e.g. user already registered or ticket sold out)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflict (e.g. CPF already exists)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event or user not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "External service (Payment Gateway) unavailable",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/events/{eventId}/registrations")
    ResponseEntity<RegistrationViewResponse> create(
            @PathVariable UUID eventId,
            @RequestBody @Valid CreateRegistrationRequest request,
            @AuthenticationPrincipal Jwt jwt
    );

    @Operation(summary = "Register for an event as a guest", description = "Creates a new user account (if not exists) and registers them for a specific event in a single guest checkout flow. If the event is paid, a billing will be automatically generated. If the user already has a pending registration, the existing registration and billing will be returned. If the user has a confirmed active registration, the process is blocked.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Guest registration created successfully (or existing pending registration retrieved)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = RegistrationViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error, user already has a confirmed registration for this event, or ticket sold out",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflict (e.g. Email or CPF already exists for another user)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event or Ticket not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "External service (Payment Gateway) unavailable",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/events/{eventId}/registrations/guest")
    ResponseEntity<RegistrationViewResponse> createForGuests(
            @PathVariable UUID eventId,
            @RequestBody @Valid CreateGuestRegistrationRequest request
    );

    @Operation(summary = "List event registrations", description = "Retrieves a paginated list of all registrations for a specific event, including user full name and profile image URL. Requires ADMIN role.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of registrations found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = RegistrationViewResponseWithUserDetails.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/events/{eventId}/registrations")
    ResponseEntity<Page<RegistrationViewResponseWithUserDetails>> getAllByEvent(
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
    ResponseEntity<RegistrationViewResponse> getRegistrationById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    );

    @Operation(summary = "Get my registrations", description = "Retrieves a paginated list of all registrations for the authenticated user, including the billing ID for each registration.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of user registrations found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = RegistrationViewResponse.class)))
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
            @PathVariable("registrationId") UUID registrationId
    );

    @Operation(summary = "Perform check-in", description = "Marks a registration as checked-in using the payload from the QR Code. Requires ADMIN role.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Check-in performed successfully"),
            @ApiResponse(responseCode = "400", description = "Registration not paid or already checked-in"),
            @ApiResponse(responseCode = "404", description = "Registration not found")
    })
    @PatchMapping("/registrations/check-in")
    ResponseEntity<RegistrationViewResponse> checkInRegistration(
            @RequestBody @Valid CheckInRequest request
    );

    @Operation(summary = "Cancel registration", description = "Cancels a registration. Paid registrations request a refund automatically when canceled within the 48h rule, but checked-in registrations cannot be canceled.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Registration cancelled successfully"),
            @ApiResponse(responseCode = "400", description = "Cancellation rule violation (e.g. checked-in registration or less than 48h before event)"),
            @ApiResponse(responseCode = "404", description = "Registration not found")
    })
    @PatchMapping("/registrations/{registrationId}/cancel")
    ResponseEntity<RegistrationViewResponse> cancelRegistration(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID registrationId
    );
}
