package br.com.maranatha.adapter.in.web.event;

import br.com.maranatha.adapter.in.web.event.dto.CreateEventRequest;
import br.com.maranatha.adapter.in.web.event.dto.EventViewResponse;
import br.com.maranatha.adapter.in.web.event.dto.SpecificEventViewResponse;
import br.com.maranatha.adapter.in.web.event.dto.UpdateEventRequest;
import br.com.maranatha.adapter.in.web.event.dto.UpdateEventStatusRequest;
import br.com.maranatha.adapter.in.web.exception.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Tag(name = "Events", description = "Endpoints for managing church events and schedules")
public interface EventApi {

    @Operation(summary = "Create new event", description = "Creates a new event record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Event created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = EventViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Event already exists",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<EventViewResponse> create(
            @RequestPart("request") @Valid CreateEventRequest request,
            @RequestPart("file") MultipartFile file
    );

    @Operation(summary = "List all events", description = "Retrieves a paginated list of all church events.")
    @GetMapping
    ResponseEntity<Page<EventViewResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Get event by slug", description = "Retrieves detailed information about a specific event using its unique slug, including the UUID of the linked album if it exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Event found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SpecificEventViewResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/slug/{slug}")
    ResponseEntity<SpecificEventViewResponse> getBySlug(@PathVariable String slug);

    @Operation(summary = "Get event by ID", description = "Retrieves detailed information about a specific event using its unique UUID, including the UUID of the linked album if it exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Event found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SpecificEventViewResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    ResponseEntity<SpecificEventViewResponse> getById(@PathVariable UUID id);
//
//    @Operation(summary = "Update event", description = "Updates an existing event's details and/or banner image.")
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "200", description = "Event updated successfully"),
//            @ApiResponse(responseCode = "400", description = "Validation error"),
//            @ApiResponse(responseCode = "404", description = "Event not found")
//    })

    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<EventViewResponse> update(
            @PathVariable UUID id,
            @RequestPart("request") @Valid UpdateEventRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    );

    @Operation(summary = "Update event status", description = "Activates or deactivates a specific church event.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PatchMapping("/{id}/status")
    ResponseEntity<EventViewResponse> updateStatus(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateEventStatusRequest request
    );

    @Operation(summary = "Delete event", description = "Removes an existing church event and its associated banner image from storage. This operation is only allowed when the event has no registrations. If registrations already exist, cancel the event instead.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Event deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Event has registrations and must be canceled instead",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event not found"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable UUID id);

    @Operation(summary = "Cancel event", description = "Cancels an existing church event without deleting registrations. The event and all its tickets are deactivated, pending registrations are canceled, and paid registrations are moved to refund requested so the scheduler can process refunds.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Event canceled successfully"),
            @ApiResponse(responseCode = "400", description = "Event already canceled",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event or billing not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PatchMapping("/{id}/cancel")
    ResponseEntity<Void> cancel(@PathVariable UUID id);
}