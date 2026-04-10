package br.com.maranatha.adapter.in.web.ministry;

import br.com.maranatha.adapter.in.web.ministry.dto.*;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.ministry.*;
import br.com.maranatha.domain.model.Ministry;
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
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ministries")
public class MinistryController implements MinistryApi {

    private final CreateMinistryUseCase createMinistryUseCase;
    private final DeleteMinistryUseCase deleteMinistryUseCase;
    private final GetAllMinistriesUseCase getAllMinistriesUseCase;
    private final GetMinistryByIdUseCase getMinistryByIdUseCase;
    private final GetAllByUserIdUseCase getAllByUserIdUseCase;
    private final GetAllMembersUseCase getAllMembersUseCase;
    private final UpdateMinistryUseCase updateMinistryUseCase;
    private final UpdateMemberRoleUseCase updateMemberRoleUseCase;
    private final AddMemberToMinistryUseCase addMemberToMinistryUseCase;
    private final RemoveMembersUseCase removeMembersUseCase;
    private final MinistryWebMapper ministryWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public MinistryController(CreateMinistryUseCase createMinistryUseCase, DeleteMinistryUseCase deleteMinistryUseCase, GetAllMinistriesUseCase getAllMinistriesUseCase, GetMinistryByIdUseCase getMinistryByIdUseCase, GetAllByUserIdUseCase getAllByUserIdUseCase, GetAllMembersUseCase getAllMembersUseCase, UpdateMinistryUseCase updateMinistryUseCase, UpdateMemberRoleUseCase updateMemberRoleUseCase, AddMemberToMinistryUseCase addMemberToMinistryUseCase, RemoveMembersUseCase removeMembersUseCase, MinistryWebMapper ministryWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createMinistryUseCase = createMinistryUseCase;
        this.deleteMinistryUseCase = deleteMinistryUseCase;
        this.getAllMinistriesUseCase = getAllMinistriesUseCase;
        this.getMinistryByIdUseCase = getMinistryByIdUseCase;
        this.getAllByUserIdUseCase = getAllByUserIdUseCase;
        this.getAllMembersUseCase = getAllMembersUseCase;
        this.updateMinistryUseCase = updateMinistryUseCase;
        this.updateMemberRoleUseCase = updateMemberRoleUseCase;
        this.addMemberToMinistryUseCase = addMemberToMinistryUseCase;
        this.removeMembersUseCase = removeMembersUseCase;
        this.ministryWebMapper = ministryWebMapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<MinistryViewResponse> create(
            @RequestPart("request") @Valid CreateMinistryRequest request,
            @RequestPart("file") MultipartFile file) throws IOException {

        CreateMinistryCommand command = new CreateMinistryCommand(
                request.name(),
                request.description(),
                request.leaderId(),
                file.getInputStream(),
                file.getContentType(),
                file.getOriginalFilename()
        );

        Ministry savedMinistry = createMinistryUseCase.execute(command);
        MinistryViewResponse response = ministryWebMapper.toViewResponse(savedMinistry);

        URI location = uriLocationBuilderHelper.buildLocationUri(savedMinistry.getId());
        return ResponseEntity.created(location).body(response);
    }

    @DeleteMapping("{ministryId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Void> delete(@PathVariable UUID ministryId) {
        deleteMinistryUseCase.execute(new DeleteMinistryCommand(ministryId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("{ministryId}")
    @Override
    public ResponseEntity<MinistryViewResponse> getById(@PathVariable UUID ministryId) {
        Ministry ministry = getMinistryByIdUseCase.execute(ministryId);
        return ResponseEntity.ok(ministryWebMapper.toViewResponse(ministry));
    }

    @GetMapping
    @Override
    public ResponseEntity<Page<MinistryViewResponse>> listAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Ministry> domainPage = getAllMinistriesUseCase.execute(page, size);

        Page<MinistryViewResponse> response = domainPage.map(ministryWebMapper::toViewResponse);

        return ResponseEntity.ok(response);
    }

    @GetMapping("my-ministries")
    @Override
    public ResponseEntity<Page<MinistryViewResponse>> listByUserId(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        UUID userId = UUID.fromString(jwt.getSubject());
        Page<Ministry> domainPage = getAllByUserIdUseCase.execute(userId, page, size);
        Page<MinistryViewResponse> response = domainPage.map(ministryWebMapper::toViewResponse);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{ministryId}/members")
    @Override
    public ResponseEntity<Page<MinistryMemberOutput>> listMembers(
            @PathVariable UUID ministryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<MinistryMemberOutput> response = getAllMembersUseCase.execute(ministryId, page, size);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{ministryId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<MinistryViewResponse> update(
            @PathVariable UUID ministryId,
            @RequestPart("request") @Valid UpdateMinistryRequest request,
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

        UpdateMinistryCommand command = new UpdateMinistryCommand(
                ministryId,
                request.name(),
                request.description(),
                request.leaderId(),
                photoStream,
                contentType,
                fileName
        );

        Ministry ministry = updateMinistryUseCase.execute(command);
        MinistryViewResponse response = ministryWebMapper.toViewResponse(ministry);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{ministryId}/members")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN') or @ministrySecurity.isLeader(#ministryId, authentication)")
    @Override
    public ResponseEntity<MinistryViewResponse> addMembers(
            @PathVariable UUID ministryId,
            @RequestBody @Valid AddMembersRequest request
    ) {
        List<NewMinistryMemberInput> membersInput = request.members().stream()
                .map(item -> new NewMinistryMemberInput(
                        item.userId(),
                        item.role()
                ))
                .toList();

        AddMembersToMinistryCommand command = new AddMembersToMinistryCommand(
                ministryId,
                membersInput
        );

        addMemberToMinistryUseCase.execute(command);

        Ministry updatedMinistry = getMinistryByIdUseCase.execute(ministryId);
        MinistryViewResponse response = ministryWebMapper.toViewResponse(updatedMinistry);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{ministryId}/members")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN') or @ministrySecurity.isLeader(#ministryId, authentication)")
    @Override
    public ResponseEntity<Void> removeMembers(
            @PathVariable UUID ministryId,
            @RequestBody @Valid RemoveMembersRequest request
            ){
        RemoveMembersCommand command = new RemoveMembersCommand(
                ministryId,
                request.membersIds()
        );

        removeMembersUseCase.execute(command);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{ministryId}/members/{memberId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Void> updateMemberRole(
            @PathVariable UUID ministryId,
            @PathVariable UUID memberId,
            @RequestBody @Valid UpdateMemberRoleRequest request
    ){
        UpdateMemberRoleCommand command = new UpdateMemberRoleCommand(
                ministryId,
                memberId,
                request.role()
        );
        updateMemberRoleUseCase.execute(command);

        return ResponseEntity.noContent().build();
    }
}