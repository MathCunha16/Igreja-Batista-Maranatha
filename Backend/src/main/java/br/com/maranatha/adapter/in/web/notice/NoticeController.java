package br.com.maranatha.adapter.in.web.notice;

import br.com.maranatha.adapter.in.web.notice.dto.CreateNoticeRequest;
import br.com.maranatha.adapter.in.web.notice.dto.NoticeViewResponse;
import br.com.maranatha.adapter.in.web.notice.dto.UpdateNoticeRequest;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.notice.*;
import br.com.maranatha.domain.model.Notice;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notices")
public class NoticeController implements NoticeApi {

    private final CreateNoticeUseCase createNoticeUseCase;
    private final DeleteNoticeUseCase deleteNoticeUseCase;
    private final GetAllNoticeUseCase getAllNoticeUseCase;
    private final UpdateNoticeUseCase updateNoticeUseCase;
    private final NoticeWebMapper noticeWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public NoticeController(CreateNoticeUseCase createNoticeUseCase, DeleteNoticeUseCase deleteNoticeUseCase,
                            GetAllNoticeUseCase getAllNoticeUseCase, UpdateNoticeUseCase updateNoticeUseCase,
                            NoticeWebMapper noticeWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createNoticeUseCase = createNoticeUseCase;
        this.deleteNoticeUseCase = deleteNoticeUseCase;
        this.getAllNoticeUseCase = getAllNoticeUseCase;
        this.updateNoticeUseCase = updateNoticeUseCase;
        this.noticeWebMapper = noticeWebMapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<NoticeViewResponse> create(
            @RequestPart("request") @Valid CreateNoticeRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @AuthenticationPrincipal Jwt jwt
    ) throws IOException {

        UUID userId = UUID.fromString(jwt.getClaimAsString("sub"));
        InputStream photoStream = (file != null) ? file.getInputStream() : null;
        String contentType = (file != null) ? file.getContentType() : null;
        String fileName = (file != null) ? file.getOriginalFilename() : null;

        CreateNoticeCommand command = new CreateNoticeCommand(
                request.title(),
                request.content(),
                request.isHighlighted(),
                userId,
                photoStream,
                contentType,
                fileName
        );

        Notice savedNotice = createNoticeUseCase.execute(command);
        NoticeViewResponse response = noticeWebMapper.toResponse(savedNotice);

        URI location = uriLocationBuilderHelper.buildLocationUri(savedNotice.getId());
        return ResponseEntity.created(location).body(response);
    }

    @DeleteMapping("/{noticeId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Void> delete(@PathVariable UUID noticeId) {
        deleteNoticeUseCase.execute(new DeleteNoticeCommand(noticeId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Override
    public ResponseEntity<Page<NoticeViewResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Notice> domainNotices = getAllNoticeUseCase.execute(page, size);

        Page<NoticeViewResponse> responses = domainNotices.map(noticeWebMapper::toResponse);

        return ResponseEntity.ok(responses);
    }

    @PatchMapping(value = "/{noticeId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<NoticeViewResponse> update(
            @PathVariable UUID noticeId,
            @RequestPart("request") @Valid UpdateNoticeRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) throws IOException {

        InputStream photoStream = null;
        String contentType = null;
        String fileName = null;

        if (file != null && !file.isEmpty()) {
            photoStream = file.getInputStream();
            contentType = file.getContentType();
            fileName = file.getOriginalFilename();
        }

        UpdateNoticeCommand command = new UpdateNoticeCommand(
                noticeId,
                request.title(),
                request.content(),
                request.isHighlighted(),
                photoStream,
                contentType,
                fileName
        );

        Notice notice = updateNoticeUseCase.execute(command);
        NoticeViewResponse response = noticeWebMapper.toResponse(notice);
        return ResponseEntity.ok(response);
    }
}
