package br.com.maranatha.adapter.in.web.song;

import br.com.maranatha.adapter.in.web.exception.ApiErrorResponse;
import br.com.maranatha.adapter.in.web.song.dto.CreateSongRequest;
import br.com.maranatha.adapter.in.web.song.dto.SongResponse;
import br.com.maranatha.adapter.in.web.song.dto.UpdateSongRequest;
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

@Tag(name = "Songs", description = "Endpoints for managing the church song repertoire")
public interface SongApi {

    @Operation(summary = "Create new song", description = "Creates a new song record in the repertoire.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Song created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SongResponse.class))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Song already exists",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    ResponseEntity<SongResponse> create(@RequestBody @Valid CreateSongRequest request);

    @Operation(summary = "Update an existing song", description = "Updates an existing song record. Fields not provided in the request body will not be changed.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Song updated successfully"),
            @ApiResponse(responseCode = "404", description = "Song not found")
    })
    @PatchMapping("/{id}")
    ResponseEntity<SongResponse> update(@PathVariable UUID id, @RequestBody @Valid UpdateSongRequest request);

    @Operation(summary = "Get song by ID", description = "Retrieves detailed information about a specific song.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Song found"),
            @ApiResponse(responseCode = "404", description = "Song not found")
    })
    @GetMapping("/{id}")
    ResponseEntity<SongResponse> getById(@PathVariable UUID id);

    @Operation(summary = "List all songs", description = "Retrieves a paginated list of all songs in the repertoire.")
    @GetMapping
    ResponseEntity<Page<SongResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Search songs", description = "Searches for songs by title or artist.")
    @GetMapping("/search")
    ResponseEntity<Page<SongResponse>> search(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Delete song by ID", description = "Permanently deletes a song from the repertoire.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Song deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Song not found")
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteById(@PathVariable UUID id);
}
