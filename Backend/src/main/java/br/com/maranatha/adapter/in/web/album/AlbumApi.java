package br.com.maranatha.adapter.in.web.album;

import br.com.maranatha.adapter.in.web.album.dto.AlbumViewResponse;
import br.com.maranatha.adapter.in.web.album.dto.CreateAlbumRequest;
import br.com.maranatha.adapter.in.web.exception.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

@Tag(name = "Albums", description = "Endpoints for managing church photo albums")
public interface AlbumApi {

    @Operation(summary = "Create new album", description = "Creates a new photo album. Can be associated with a Culto or an Event.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Album created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AlbumViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error (invalid data or image type)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied (ADMIN scope required)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Associated Culto or Event not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Error during file upload/processing",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<AlbumViewResponse> create(
            @RequestPart("request") @Valid CreateAlbumRequest request,
            @RequestPart("file") MultipartFile file
    );

    @Operation(summary = "Get album by ID", description = "Retrieves a photo album and its photos by its unique identifier.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Album retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AlbumViewResponse.class))),
            @ApiResponse(responseCode = "404", description = "Album not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    ResponseEntity<AlbumViewResponse> getById(@PathVariable UUID id);

    @Operation(summary = "Get all albums (Paginated)", description = "Retrieves a paginated list of all photo albums.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Albums retrieved successfully")
    })
    @GetMapping
    ResponseEntity<Page<AlbumViewResponse>> getAll(
            @Parameter(description = "Page number (0..N)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Delete album", description = "Deletes an existing photo album and its cover photo from storage.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Album deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied (ADMIN scope required)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Album not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteById(@PathVariable UUID id);
}
