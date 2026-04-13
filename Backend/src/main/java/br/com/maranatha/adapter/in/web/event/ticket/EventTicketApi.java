package br.com.maranatha.adapter.in.web.event.ticket;

import br.com.maranatha.adapter.in.web.event.ticket.dto.CreateEventTicketRequest;
import br.com.maranatha.adapter.in.web.event.ticket.dto.EventTicketViewResponse;
import br.com.maranatha.adapter.in.web.event.ticket.dto.UpdateEventTicketRequest;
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

import java.util.UUID;

@Tag(name = "Event Tickets", description = "Endpoints for managing event ticket types and lots")
@RequestMapping("/api/v1/events/{eventId}/tickets")
public interface EventTicketApi {

    @Operation(summary = "Create new ticket type", description = "Creates a new ticket type (lot) for a specific event")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ticket created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = EventTicketViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    ResponseEntity<EventTicketViewResponse> create(
            @PathVariable UUID eventId,
            @RequestBody @Valid CreateEventTicketRequest request
    );

    @Operation(summary = "Update ticket", description = "Updates an existing ticket type's details.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ticket updated successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = EventTicketViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation or business rule error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Event or Ticket not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping("/{id}")
    ResponseEntity<EventTicketViewResponse> update(
            @PathVariable UUID eventId,
            @PathVariable UUID id,
            @RequestBody @Valid UpdateEventTicketRequest request
    );

    @Operation(summary = "Get ticket by ID and Event ID", description = "Retrieves detailed information about a specific ticket type for a specific event.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ticket found"),
            @ApiResponse(responseCode = "404", description = "Event or Ticket not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    ResponseEntity<EventTicketViewResponse> getByIdAndEventId(
            @PathVariable UUID eventId,
            @PathVariable UUID id
    );

    @Operation(summary = "List all tickets for an event", description = "Retrieves a paginated list of all ticket types (lots) for a specific event.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tickets retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    ResponseEntity<Page<EventTicketViewResponse>> getAllByEvent(
            @PathVariable UUID eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Deactivate ticket", description = "Deactivates a specific ticket type for an event. This is a soft delete.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ticket deactivated successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Event or Ticket not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deactivateEventTicket(
            @PathVariable UUID eventId,
            @PathVariable UUID id
    );
}
