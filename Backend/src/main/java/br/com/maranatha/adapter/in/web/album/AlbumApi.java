package br.com.maranatha.adapter.in.web.album;

import br.com.maranatha.adapter.in.web.album.dto.AlbumViewResponse;
import br.com.maranatha.adapter.in.web.album.dto.CreateAlbumRequest;
import br.com.maranatha.adapter.in.web.album.dto.CreatePhotoRequest;
import br.com.maranatha.adapter.in.web.album.dto.PhotoViewResponse;
import br.com.maranatha.adapter.in.web.album.dto.ImportGooglePhotosRequest;
import br.com.maranatha.adapter.in.web.album.dto.N8nImportCallbackRequest;
import br.com.maranatha.adapter.in.web.exception.ApiErrorResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
            @Parameter(description = "Album data (JSON)", required = true)
            @RequestPart("request") @Valid CreateAlbumRequest request,
            @Parameter(description = "Cover photo file", required = true)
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
    ResponseEntity<AlbumViewResponse> getById(@Parameter(description = "Album ID") @PathVariable UUID id);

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

    @Operation(summary = "Update album", description = "Updates an existing photo album. The file part is optional.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Album updated successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AlbumViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied (ADMIN scope required)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Album not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Error during file upload/processing",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<AlbumViewResponse> update(
            @Parameter(description = "Album ID") @PathVariable UUID id,
            @Parameter(description = "Album data (JSON)") @RequestPart("request")  CreateAlbumRequest request,
            @Parameter(description = "New cover photo file (optional)") @RequestPart(value = "file", required = false) MultipartFile file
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
    ResponseEntity<Void> deleteById(@Parameter(description = "Album ID") @PathVariable UUID id);

    @Operation(summary = "Add photo to album", description = "Uploads a new photo to an existing album.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Photo added successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = PhotoViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error or invalid image type",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied (ADMIN scope required)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Album not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Error during file upload to storage",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(value = "/{albumId}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<PhotoViewResponse> addPhoto(
            @Parameter(description = "Album ID") @PathVariable UUID albumId,
            @Parameter(description = "Photo metadata (optional caption)") @RequestPart(value = "request", required = false) @Valid CreatePhotoRequest request,
            @Parameter(description = "Photo file", required = true) @RequestPart(value = "file", required = true) MultipartFile file
    );

    @Operation(summary = "Get photo by ID", description = "Retrieves a single photo by its unique identifier.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Photo retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = PhotoViewResponse.class))),
            @ApiResponse(responseCode = "404", description = "Photo not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/photos/{photoId}")
    ResponseEntity<PhotoViewResponse> getPhotoById(
            @Parameter(description = "Photo ID") @PathVariable UUID photoId
    );

    @Operation(summary = "Get all photos by album (Paginated)", description = "Retrieves a paginated list of all photos belonging to a specific album.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Photos retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Album not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{albumId}/photos")
    ResponseEntity<Page<PhotoViewResponse>> getAllPhotosByAlbum(
            @Parameter(description = "Album ID") @PathVariable UUID albumId,
            @Parameter(description = "Page number (0..N)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Items per page", example = "20") @RequestParam(defaultValue = "20") int size
    );

    @Operation(summary = "Delete photo", description = "Deletes a photo from the album and from storage.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Photo deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied (ADMIN scope required)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Photo not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/photos/{photoId}")
    ResponseEntity<Void> deletePhoto(
            @Parameter(description = "Photo ID") @PathVariable UUID photoId
    );

    @Operation(summary = "Update photo caption", description = "Updates the caption of an existing photo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Caption updated successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = PhotoViewResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied (ADMIN scope required)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Photo not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping(value = "/photos/{photoId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<PhotoViewResponse> updatePhotoCaption(
            @Parameter(description = "Photo ID") @PathVariable UUID photoId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Updated caption data", required = true)
            @RequestBody @Valid CreatePhotoRequest updateRequest
    );

    @Operation(summary = "Import photos from Google Photos", description = "Triggers an asynchronous background process via n8n to import photos from a public shared Google Photos album link.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Import process accepted and started in background"),
            @ApiResponse(responseCode = "400", description = "Invalid URL or parameters",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied (ADMIN scope required)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Album not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(value = "/{albumId}/import-google-photos", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> importGooglePhotos(
            @Parameter(description = "Local Album ID") @PathVariable UUID albumId,
            @RequestBody @Valid ImportGooglePhotosRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt
    );

    @Operation(summary = "Callback webhook for Google Photos import", description = "Webhook endpoint called by n8n to report the success or failure of the Google Photos import process.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Callback processed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body or parameters",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied (ADMIN scope required)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Album or user not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(value = "/import-callback", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> importCallback(
            @RequestBody @Valid N8nImportCallbackRequest request
    );
}
