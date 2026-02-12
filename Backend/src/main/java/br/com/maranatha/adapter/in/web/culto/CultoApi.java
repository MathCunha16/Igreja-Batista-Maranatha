package br.com.maranatha.adapter.in.web.culto;

import br.com.maranatha.adapter.in.web.culto.dto.CreateCultoRequest;
import br.com.maranatha.adapter.in.web.culto.dto.CreateCultoResponse;
import br.com.maranatha.adapter.in.web.exception.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Cultos", description = "Endpoints for managing worship services and setlists")
public interface CultoApi {

    @Operation(summary = "Create new worship service",
            description = "Creates a worship service record. It is mandatory to provide either an image (upload) OR a valid YouTube URL. If both are provided, the uploaded image takes priority.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Worship service created successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = CreateCultoResponse.class))),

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
    ResponseEntity<CreateCultoResponse> create(
            @RequestPart("request") @Valid CreateCultoRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    );
}