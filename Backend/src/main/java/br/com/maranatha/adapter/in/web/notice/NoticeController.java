package br.com.maranatha.adapter.in.web.notice;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import br.com.maranatha.adapter.in.web.notice.dto.CreateNoticeRequest;
import br.com.maranatha.adapter.in.web.notice.dto.NoticeView;
import br.com.maranatha.adapter.in.web.notice.dto.UpdateNoticeRequest;
import br.com.maranatha.application.port.in.notice.CreateNoticeCommand;
import br.com.maranatha.application.port.in.notice.CreateNoticeUseCase;
import br.com.maranatha.application.port.in.notice.DeleteNoticeCommand;
import br.com.maranatha.application.port.in.notice.DeleteNoticeUseCase;
import br.com.maranatha.application.port.in.notice.GetAllNoticeUseCase;
import br.com.maranatha.application.port.in.notice.UpdateNoticeCommand;
import br.com.maranatha.application.port.in.notice.UpdateNoticeUseCase;
import br.com.maranatha.domain.model.Notice;

@RestController
@RequestMapping("/api/v1/notices")
public class NoticeController implements NoticeApi {

    private final CreateNoticeUseCase createNoticeUseCase;
    private final DeleteNoticeUseCase deleteNoticeUseCase;
    private final GetAllNoticeUseCase getAllNoticeUseCase;
    private final UpdateNoticeUseCase updateNoticeUseCase;
    private final NoticeWebMapper noticeWebMapper;

    public NoticeController(CreateNoticeUseCase createNoticeUseCase, DeleteNoticeUseCase deleteNoticeUseCase,
            GetAllNoticeUseCase getAllNoticeUseCase, UpdateNoticeUseCase updateNoticeUseCase,
            NoticeWebMapper noticeWebMapper) {
        this.createNoticeUseCase = createNoticeUseCase;
        this.deleteNoticeUseCase = deleteNoticeUseCase;
        this.getAllNoticeUseCase = getAllNoticeUseCase;
        this.updateNoticeUseCase = updateNoticeUseCase;
        this.noticeWebMapper = noticeWebMapper;
    }

    @PostMapping
    @Override
    public ResponseEntity<NoticeView> create(@RequestBody CreateNoticeRequest request,
            @RequestParam("file") MultipartFile file) {
        CreateNoticeCommand command = noticeWebMapper.toCreateCommand(request);
        Notice notice = createNoticeUseCase.execute(command);
        NoticeView response = noticeWebMapper.toResponse(notice);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{noticeId}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable UUID noticeId) {
        deleteNoticeUseCase.execute(new DeleteNoticeCommand(noticeId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Override
    public ResponseEntity<List<NoticeView>> getAll() {
        List<Notice> notices = getAllNoticeUseCase.execute();
        List<NoticeView> responses = notices.stream().map(noticeWebMapper::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PatchMapping("/{noticeId}")
    @Override
    public ResponseEntity<NoticeView> update(@RequestBody UpdateNoticeRequest request,
            @PathVariable UUID noticeId,
            @RequestParam("file") MultipartFile file) {
        UpdateNoticeCommand command = noticeWebMapper.toUpdateCommand(request);
        Notice notice = updateNoticeUseCase.execute(command);
        NoticeView response = noticeWebMapper.toResponse(notice);
        return ResponseEntity.ok(response);
    }
}
