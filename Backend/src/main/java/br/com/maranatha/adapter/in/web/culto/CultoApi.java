package br.com.maranatha.adapter.in.web.culto;

import br.com.maranatha.adapter.in.web.culto.dto.*;
import br.com.maranatha.adapter.in.web.exception.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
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

@Tag(name = "Cultos", description = "Endpoints for managing worship services and setlists")
public interface CultoApi {

    @Operation(summary = "Create new worship service",
            description = "Creates a worship service record. It is mandatory to provide either an image (upload) OR a valid YouTube URL. If both are provided, the uploaded image takes priority.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Worship service created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = CultoViewResponse.class))),

            @ApiResponse(responseCode = "400", description = "Validation error, invalid file type, invalid YouTube URL, or business rule violation",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid or expired token)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "403", description = "Access denied (Requires ADMIN role)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "502", description = "Error processing file upload (Storage)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    ResponseEntity<CultoViewResponse> create(
            @RequestPart("request") @Valid CreateCultoRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    );

    @Operation(summary = "Update an existing worship service",
            description = "Updates an existing worship service record. Fields not provided in the request body will not be changed. You can optionally provide a new image file or a YouTube URL. If both are provided, the uploaded image takes priority.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Worship service updated successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = CultoViewResponse.class))),

            @ApiResponse(responseCode = "400", description = "Validation error, invalid file type, invalid YouTube URL, or business rule violation",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid or expired token)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "403", description = "Access denied (Requires ADMIN role)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "404", description = "Worship service not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "502", description = "Error processing file upload (Storage)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping("/{id}")
    ResponseEntity<CultoViewResponse> update(
            @PathVariable UUID id,
            @RequestPart("request") @Valid UpdateCultoRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    );

    @Operation(summary = "Get worship service by ID",
            description = "Retrieves detailed information about a specific worship service, including its ordered setlist and whether there is currently an album linked to it.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Worship service found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = GetCultoByIdResponse.class))),

            @ApiResponse(responseCode = "404", description = "Worship service not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    ResponseEntity<GetCultoByIdResponse> getById(@PathVariable UUID id);

    @Operation(summary = "List all worship services",
            description = "Retrieves a paginated list of worship services.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Page.class))),

            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    ResponseEntity<Page<CultoListResponse>> getAll(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Delete worship service by ID",
            description = "Permanently deletes a worship service. If the service has an uploaded thumbnail, it will also be removed from storage. YouTube thumbnails are not affected. If there is an album linked to the service, the request body defines whether the album should also be deleted or only unlinked from the culto before deletion.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Worship service deleted successfully"),

            @ApiResponse(responseCode = "404", description = "Worship service not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "403", description = "Access denied (Requires ADMIN role)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteById(
            @PathVariable UUID id,
            @RequestBody(
                    description = "If true, deletes the linked album together with the culto. If false, keeps the album and only removes its culto association.",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(type = "boolean", example = "false"),
                            examples = {
                                    @ExampleObject(name = "Unlink linked album", value = "false"),
                                    @ExampleObject(name = "Delete linked album", value = "true")
                            }
                    )
            )
            @org.springframework.web.bind.annotation.RequestBody boolean shouldDeleteAlbum
    );

    @Operation(summary = "Search worship services",
            description = "Searches for worship services by title or preacher name. Returns a paginated list of matches.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Page.class))),

            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/search")
    ResponseEntity<Page<CultoListResponse>> search(
            @Parameter(description = "Search term (title or preacher name). If omitted, returns the same result as the paginated list endpoint.", example = "Domingo")
            @RequestParam(required = false) String query,

            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Add song to worship service setlist",
            description = "Adds an existing song to the specified worship service setlist at a specific position.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Song added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid payload or position",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied (Requires ADMIN role)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Worship service or song not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Song already exists in this setlist",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/{id}/songs")
    ResponseEntity<Void> addSong(@PathVariable UUID id, @RequestBody @Valid AddSongRequest request);

    @Operation(summary = "Remove song from worship service setlist",
            description = "Removes a song from the specified worship service setlist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Song removed successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied (Requires ADMIN role)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Worship service not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}/songs/{songId}")
    ResponseEntity<Void> removeSong(@PathVariable UUID id, @PathVariable UUID songId);

    @Operation(summary = "Reorder worship service setlist",
            description = "Updates the positions of songs in the specified worship service setlist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Setlist reordered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid payload or empty setlist",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied (Requires ADMIN role)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Worship service or song not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping("/{id}/songs/reorder")
    ResponseEntity<Void> reorderSetlist(@PathVariable UUID id, @RequestBody @Valid ReorderSetlistRequest request);

}