package br.com.maranatha.adapter.in.web.notice;

import br.com.maranatha.adapter.in.web.notice.dto.CreateNoticeRequest;
import br.com.maranatha.adapter.in.web.notice.dto.NoticeViewResponse;
import br.com.maranatha.adapter.in.web.notice.dto.UpdateNoticeRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Tag(name = "Notice Management", description = "Endpoints for notice management.")
@SuppressWarnings("unused")
public interface NoticeApi {

    @Operation(
            summary = "Create a new notice (Admin only)",
            description = "Creates a new notice/news item with an image. " +
                    "Requires MULTIPART_FORM_DATA. The 'request' part must be a JSON string. " +
                    "**Restricted to Administrators.**"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Notice created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input (e.g. invalid JSON or missing file)", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized (Invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (User is not an Admin)", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    ResponseEntity<NoticeViewResponse> create(
            @Parameter(
                    description = "Notice data (JSON)",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
            @RequestPart("request") @Valid CreateNoticeRequest request,

            @Parameter(
                    description = "Image file (JPEG/PNG)",
                    required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)
            )
            @RequestPart(value = "file", required = false) MultipartFile file,

            @Parameter(hidden = true)
            Jwt jwt
    ) throws IOException;

    @Operation(summary = "Delete a notice", description = "Deletes a notice in the system.")
    ResponseEntity<Void> delete(
            @Parameter(description = "Notice ID") UUID noticeId);

    @Operation(
            summary = "List all notices (Paginated)",
            description = "Returns a paginated list of all registered notices. You can control the page number and size."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Page retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    ResponseEntity<Page<NoticeViewResponse>> getAll(
            @Parameter(description = "Page number (0..N)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Items per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(
            summary = "Update a notice (Admin only)",
            description = "Updates an existing notice. Send the JSON data in the 'request' part. " +
                    "The 'file' part is optional: if sent, it replaces the current image."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notice updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (Admin only)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Notice not found", content = @Content)
    })
    ResponseEntity<NoticeViewResponse> update(
            @Parameter(description = "Notice ID", required = true)
            @PathVariable UUID noticeId,

            @Parameter(
                    description = "Notice update data (JSON)",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)
            )
            @RequestPart("request") @Valid UpdateNoticeRequest request,

            @Parameter(
                    description = "New image file (Optional)",
                    required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)
            )
            @RequestPart(value = "file", required = false) MultipartFile file
    ) throws IOException;
}