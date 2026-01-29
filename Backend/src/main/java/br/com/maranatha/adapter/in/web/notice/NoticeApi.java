package br.com.maranatha.adapter.in.web.notice;

import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import br.com.maranatha.adapter.in.web.notice.dto.CreateNoticeRequest;
import br.com.maranatha.adapter.in.web.notice.dto.NoticeView;
import br.com.maranatha.adapter.in.web.notice.dto.UpdateNoticeRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Notice Management", description = "Endpoints for notice management.")
@SuppressWarnings("unused")
public interface NoticeApi {

    @Operation(summary = "Create a new notice", description = "Creates a new notice in the system.")
    ResponseEntity<NoticeView> create(
            @RequestBody(description = "Notice creation data") CreateNoticeRequest request,
            @Parameter(description = "Image file (JPEG/PNG)", content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE)) MultipartFile file);

    @Operation(summary = "Delete a notice", description = "Deletes a notice in the system.")
    ResponseEntity<Void> delete(
            @Parameter(description = "Notice ID") UUID noticeId);

    @Operation(summary = "Get all notices", description = "Gets all notices in the system.")
    ResponseEntity<List<NoticeView>> getAll();

    @Operation(summary = "Update a notice", description = "Updates a notice in the system.")
    ResponseEntity<NoticeView> update(
            @RequestBody(description = "Notice update data") UpdateNoticeRequest request,
            @Parameter(description = "Notice ID") UUID noticeId,
            @Parameter(description = "Image file (JPEG/PNG)", content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE)) MultipartFile file);

}
